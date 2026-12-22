export type ClientErrorCode = 'invalid-request' | 'network' | 'aborted' | 'not-authorized' | 'not-found' | 'http-error' | 'invalid-contract' | 'incompatible-version';

export class MetadataClientError extends Error {
  constructor(readonly code: ClientErrorCode) {
    super(`Metadata request failed: ${code}`);
    this.name = 'MetadataClientError';
  }
}

export interface TranslationLabel { readonly key: string; readonly defaultValue: string; }
export interface MetadataField {
  readonly name: string;
  readonly type: 'string' | 'boolean' | 'integer' | 'decimal' | 'date' | 'time' | 'datetime' | 'enum';
  readonly valueEncoding: 'string' | 'boolean' | 'integer-string' | 'decimal-string' | 'iso-date' | 'iso-time' | 'iso-datetime' | 'enum-string';
  readonly component: string;
  readonly nullable: boolean;
  readonly required: boolean;
  readonly validation?: { readonly kind: 'not-empty' };
  readonly label: TranslationLabel;
  readonly options?: readonly { readonly value: string; readonly label: TranslationLabel }[];
}
export interface MetadataDocument {
  readonly schemaVersion: 'poc-3'; readonly resource: string; readonly view: 'form'; readonly viewType: 'form';
  readonly title: TranslationLabel; readonly fields: readonly MetadataField[];
}
export interface ResourceCatalog { readonly schemaVersion: 'poc-3'; readonly resources: readonly string[]; }
export interface MetadataDecoder {
  metadata(value: unknown): MetadataDocument;
  catalog(value: unknown): ResourceCatalog;
}
export type MetadataFetch = (url: string, init: RequestInit) => Promise<Response>;

export function createMetadataClient(fetcher: MetadataFetch, decoder: MetadataDecoder, basePath = '/api/ui/v1') {
  if (!/^\/(?:[A-Za-z0-9_-]+\/)*[A-Za-z0-9_-]+$/.test(basePath)) throw new MetadataClientError('invalid-request');
  function identifier(value: string): string {
    if (!/^[A-Za-z][A-Za-z0-9]*$/.test(value)) throw new MetadataClientError('invalid-request');
    return value;
  }
  async function request(path: string, signal?: AbortSignal): Promise<unknown> {
    let response: Response;
    try {
      response = await fetcher(basePath + path, { method: 'GET', headers: { Accept: 'application/json' },
        credentials: 'same-origin', redirect: 'error', cache: 'no-store', ...(signal === undefined ? {} : { signal }) });
    } catch {
      throw new MetadataClientError(signal?.aborted ? 'aborted' : 'network');
    }
    if (!response.ok) {
      if (response.status === 401 || response.status === 403) throw new MetadataClientError('not-authorized');
      if (response.status === 404) throw new MetadataClientError('not-found');
      throw new MetadataClientError('http-error');
    }
    const mediaType = String(response.headers.get('content-type'));
    if (!/^application\/json(?:\s*;|$)/i.test(mediaType)) throw new MetadataClientError('invalid-contract');
    try { return await response.json(); }
    catch { throw new MetadataClientError('invalid-contract'); }
  }
  async function document(resource: string, path: string, signal?: AbortSignal): Promise<MetadataDocument> {
    const value = decoder.metadata(await request(path, signal));
    if (value.resource !== resource) throw new MetadataClientError('invalid-contract');
    return value;
  }
  return {
    async resources(signal?: AbortSignal): Promise<ResourceCatalog> { return decoder.catalog(await request('/resources', signal)); },
    async resource(resource: string, signal?: AbortSignal): Promise<MetadataDocument> {
      return document(resource, '/resources/' + identifier(resource), signal);
    },
    async view(resource: string, view: string, signal?: AbortSignal): Promise<MetadataDocument> {
      identifier(resource); identifier(view);
      const value = await document(resource, '/resources/' + resource + '/views/' + view, signal);
      if (value.view !== view) throw new MetadataClientError('invalid-contract');
      return value;
    },
  };
}
