import http from 'k6/http';
import { check, fail } from 'k6';

function envNumber(name, defaultValue) {
  const value = Number(__ENV[name]);
  return Number.isFinite(value) && value >= 0 ? value : defaultValue;
}

const BASE_URL = (__ENV.BASE_URL || 'http://twitter-backend.twitter.svc.cluster.local:8080')
  .replace(/\/+$/, '');
const TARGET_PATH = __ENV.TARGET_PATH || '/api/v1/publicaciones?pagina=0&tamanio=20';

export const options = {
  // Evita guardar en memoria todos los cuerpos del feed durante la prueba.
  discardResponseBodies: true,
  scenarios: {
    autoscaling: {
      // Mantiene una tasa de peticiones conocida aunque la API se vuelva lenta.
      executor: 'ramping-arrival-rate',
      startRate: envNumber('START_RATE', 5),
      timeUnit: '1s',
      preAllocatedVUs: envNumber('PRE_ALLOCATED_VUS', 50),
      maxVUs: envNumber('MAX_VUS', 300),
      stages: [
        { duration: __ENV.WARMUP_DURATION || '30s', target: envNumber('LOW_RATE', 80) },
        { duration: __ENV.STEP_DURATION || '1m30s', target: envNumber('MEDIUM_RATE', 300) },
        { duration: __ENV.PEAK_DURATION || '2m30s', target: envNumber('HIGH_RATE', 600) },
        { duration: __ENV.RAMP_DOWN_DURATION || '30s', target: 0 },
      ],
      gracefulStop: '30s',
    },
  },
  thresholds: {
    'checks{endpoint:feed}': ['rate>0.99'],
    'http_req_failed{endpoint:feed}': ['rate<0.01'],
    'http_req_duration{endpoint:feed}': ['p(95)<1000'],
  },
};

function authRequest() {
  const email = __ENV.TEST_EMAIL;
  const password = __ENV.TEST_PASSWORD;
  const autoRegister = (__ENV.AUTO_REGISTER || '').toLowerCase() === 'true';
  const requestParams = {
    headers: { 'Content-Type': 'application/json' },
    responseType: 'text',
    tags: { endpoint: 'setup-auth' },
  };

  if (email && password) {
    return http.post(
      `${BASE_URL}/api/v1/auth/login`,
      JSON.stringify({ email, password }),
      requestParams,
    );
  }

  if (!autoRegister) {
    fail('Define TEST_EMAIL y TEST_PASSWORD, o usa AUTO_REGISTER=true.');
  }

  const uniqueEmail = `k6-${Date.now()}@load.test`;
  const generatedPassword = 'K6-load-test-2026!';

  console.log(`Registrando un usuario de prueba: ${uniqueEmail}`);
  return http.post(
    `${BASE_URL}/api/v1/auth/registro`,
    JSON.stringify({
      nombre: 'K6 Load Test',
      email: uniqueEmail,
      password: generatedPassword,
    }),
    requestParams,
  );
}

export function setup() {
  const response = authRequest();
  const authenticated = check(response, {
    'autenticacion correcta': (res) => res.status === 200 || res.status === 201,
  });

  if (!authenticated) {
    fail(`No se pudo autenticar: HTTP ${response.status} ${response.body || ''}`);
  }

  let body;
  try {
    body = response.json();
  } catch (error) {
    fail(`La autenticacion no devolvio JSON valido: ${error.message}`);
  }

  if (!body.accessToken) {
    fail('La autenticacion no devolvio accessToken.');
  }

  return { token: body.accessToken };
}

export default function (data) {
  const response = http.get(`${BASE_URL}${TARGET_PATH}`, {
    headers: { Authorization: `Bearer ${data.token}` },
    responseType: 'none',
    tags: { endpoint: 'feed' },
  });

  check(response, {
    'feed responde 200': (res) => res.status === 200,
  }, { endpoint: 'feed' });
}
