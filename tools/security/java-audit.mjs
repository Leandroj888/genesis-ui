import { readFile, mkdir, writeFile } from 'node:fs/promises';
import { pathToFileURL } from 'node:url';

export async function scanInventory(bom, query) {
  if (bom.bomFormat !== 'CycloneDX' || !Array.isArray(bom.components) || bom.components.length === 0) throw new Error('Inventário Java ausente ou inválido.');
  const packages = new Set();
  for (const component of bom.components) {
    if (component.group === 'local.genesis') continue;
    if (typeof component.purl !== 'string' || !component.purl.startsWith('pkg:maven/') || typeof component.version !== 'string' || !component.version) throw new Error('Componente sem identificação Maven verificável.');
    packages.add(component.purl);
  }
  if (packages.size === 0) throw new Error('Inventário sem dependências públicas.');
  const findings = [];
  const identifiers = [...packages].sort();
  for (let start = 0; start < identifiers.length; start += 80) {
    let pending = identifiers.slice(start, start + 80).map(purl => ({ package: { purl } }));
    const visited = new Set();
    while (pending.length > 0) {
      const response = await query({ queries: pending });
      if (!Array.isArray(response.results) || response.results.length !== pending.length) throw new Error('Resposta OSV incompleta.');
      const next = [];
      response.results.forEach((result, index) => {
        if (!result || typeof result !== 'object' || ('vulns' in result && !Array.isArray(result.vulns))) throw new Error('Resposta OSV inválida.');
        const purl = pending[index].package.purl;
        for (const vulnerability of result.vulns ?? []) {
          if (typeof vulnerability.id !== 'string' || !vulnerability.id) throw new Error('Vulnerabilidade sem identificador.');
          findings.push({ purl, id: vulnerability.id });
        }
        if ('next_page_token' in result) {
          if (typeof result.next_page_token !== 'string') throw new Error('Paginação OSV inválida.');
          if (result.next_page_token) {
            const key = purl + ':' + result.next_page_token;
            if (visited.has(key)) throw new Error('Paginação OSV repetida.');
            visited.add(key);
            next.push({ package: { purl }, page_token: result.next_page_token });
          }
        }
      });
      pending = next;
    }
  }
  return { source: 'https://api.osv.dev/v1/querybatch', checkedAt: new Date().toISOString(), packages: identifiers, findings };
}

async function main() {
  await mkdir('reports/security', { recursive: true });
  try {
    const bom = JSON.parse(await readFile('java/target/bom.json', 'utf8'));
    const report = await scanInventory(bom, async body => {
      const response = await fetch('https://api.osv.dev/v1/querybatch', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body), signal: AbortSignal.timeout(30000) });
      if (!response.ok) throw new Error('Consulta OSV indisponível.');
      return response.json();
    });
    await writeFile('reports/security/java-audit.json', JSON.stringify(report, null, 2) + '\n');
    console.log(`Auditoria Java: ${report.packages.length} dependências públicas; ${report.findings.length} ocorrências.`);
    if (report.findings.length) process.exitCode = 1;
  } catch {
    await writeFile('reports/security/java-audit.json', JSON.stringify({ checkedAt: new Date().toISOString(), error: 'Auditoria Java não verificada.' }) + '\n');
    console.error('Auditoria Java não verificada; gate bloqueado.');
    process.exitCode = 1;
  }
}
if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) await main();
