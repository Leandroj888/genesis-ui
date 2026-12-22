import { defineConfig } from '@playwright/test';
import { fileURLToPath } from 'node:url';
import { randomUUID } from 'node:crypto';
const password=process.env.GENESIS_E2E_PASSWORD ?? randomUUID();
process.env.GENESIS_E2E_PASSWORD=password;
export default defineConfig({
  testDir:'../tests/e2e',workers:1,retries:0,timeout:30000,
  reporter:[['list'],['html',{outputFolder:fileURLToPath(new URL('../reports/playwright', import.meta.url)),open:'never'}],['json',{outputFile:fileURLToPath(new URL('../reports/e2e-results.json', import.meta.url))}]],
  outputDir:fileURLToPath(new URL('../reports/e2e-artifacts', import.meta.url)),
  use:{baseURL:'http://127.0.0.1:8091',httpCredentials:{username:'demo',password},browserName:'chromium',viewport:{width:1360,height:1050},trace:'retain-on-failure',screenshot:'only-on-failure'},
  webServer:{cwd:fileURLToPath(new URL('../', import.meta.url)),command:'java -jar examples/rest-demo/target/genesis-rest-demo-0.0.0-SNAPSHOT.jar --server.address=127.0.0.1 --server.port=8091 --spring.main.banner-mode=off --spring.web.resources.static-locations=file:./examples/visual-demo/dist/',url:'http://127.0.0.1:8091',reuseExistingServer:false,timeout:60000,env:{GENESIS_DEMO_PASSWORD:password}}
});
