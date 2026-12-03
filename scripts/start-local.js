// Dedicated Windows-friendly localhost launch; normal start and deployment are unchanged.
import { existsSync } from 'node:fs';

process.env.PORT = '8081';
process.env.APP_ORIGIN = 'http://localhost:8081';

const inlineKey = process.env.ESIGNET_PRIVATE_JWK || process.env.CLIENT_PRIVATE_KEY;
if (!inlineKey && !process.env.ESIGNET_PRIVATE_JWK_FILE && existsSync('./secrets/client.jwk')) {
  process.env.ESIGNET_PRIVATE_JWK_FILE = './secrets/client.jwk';
}
if (!inlineKey && (!process.env.ESIGNET_PRIVATE_JWK_FILE || !existsSync(process.env.ESIGNET_PRIVATE_JWK_FILE))) {
  console.warn('Local eSignet signing key missing. Use the registered private JWK in secrets/client.jwk or configure ESIGNET_PRIVATE_JWK_FILE in .env. Sign-in cannot complete without it.');
}
console.log('Local portal: http://localhost:8081');
console.log('Required registered callback: http://localhost:8081/api/auth/callback');

// Import after setting environment variables because config.js reads them at module load.
await import('../mock-relying-party-service/index.js');
