import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    charge: {
      executor: 'constant-arrival-rate',
      rate: 100,
      timeUnit: '1s',
      duration: '2m',
      preAllocatedVUs: 50,
    },
  },
};

export default function () {
  const res = http.get('http://nodejs-backend:3000/api/items');
  check(res, { 'statut 200': (r) => r.status === 200 });
}
