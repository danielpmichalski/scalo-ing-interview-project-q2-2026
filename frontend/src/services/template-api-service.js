const DELAY = 150;

function delay(value) {
  return new Promise(resolve => setTimeout(() => resolve(value), DELAY));
}

function makeId() {
  return crypto.randomUUID();
}

let templates = [
  {
    id: makeId(),
    name: 'Srebro niebezpiecznie tanie!',
    subject: 'Srebro niebezpiecznie tanie!',
    body: 'Uwaga! Srebro bardzo tanie!',
    active: true,
    recipients: [
      { id: makeId(), email: 'ktos@gdziestam.com' },
      { id: makeId(), email: 'nikt@gdziestam.com' },
    ],
    rules: [
      { id: makeId(), operator: 'ITEM_IS', operand: 'silver' },
      { id: makeId(), operator: 'PRICE_LTE', operand: '60.00' },
      { id: makeId(), operator: 'PRICE_GTE', operand: '46.50' },
    ],
  },
  {
    id: makeId(),
    name: 'Cena złota szaleje',
    subject: 'Cena złota szaleje',
    body: 'Cena złota przekroczyła wartość graniczną, ale nie przekroczyła wartości kosmicznej.',
    active: true,
    recipients: [
      { id: makeId(), email: 'andrzej@gdziestam.com' },
      { id: makeId(), email: 'anna@gdziestam.com' },
    ],
    rules: [
      { id: makeId(), operator: 'ITEM_IS', operand: 'gold' },
      { id: makeId(), operator: 'PRICE_GTE', operand: '1350.00' },
      { id: makeId(), operator: 'PRICE_LT', operand: '1400.00' },
    ],
  },
  {
    id: makeId(),
    name: 'Srebro rekordowo tanie od roku',
    subject: 'Srebro rekordowo tanie od roku',
    body: 'Srebro najtańsze od roku!',
    active: true,
    recipients: [
      { id: makeId(), email: 'janina@gdziestam.com' },
      { id: makeId(), email: 'grazyna@gdziestam.com' },
    ],
    rules: [
      { id: makeId(), operator: 'ITEM_IS', operand: 'silver' },
      { id: makeId(), operator: 'PRICE_LT', operand: '59.99' },
    ],
  },
  {
    id: makeId(),
    name: 'Platyna droga jak nigdy!',
    subject: 'Platyna droga jak nigdy!',
    body: '',
    active: true,
    recipients: [],
    rules: [],
  },
];

function cloneTemplate(t) {
  return {
    ...t,
    recipients: t.recipients.map(r => ({ ...r })),
    rules: t.rules.map(r => ({ ...r })),
  };
}

export function fetchAll() {
  return delay(templates.map(cloneTemplate));
}

export function fetchOne(id) {
  const t = templates.find(t => t.id === id);
  if (!t) return Promise.reject(new Error(`Template ${id} not found`));
  return delay(cloneTemplate(t));
}

export function create(dto) {
  const template = {
    id: makeId(),
    active: true,
    recipients: [],
    rules: [],
    ...dto,
  };
  templates = [...templates, template];
  return delay(cloneTemplate(template));
}

export function update(id, dto) {
  const index = templates.findIndex(t => t.id === id);
  if (index === -1) return Promise.reject(new Error(`Template ${id} not found`));
  const updated = { ...templates[index], ...dto, id };
  templates = [...templates.slice(0, index), updated, ...templates.slice(index + 1)];
  return delay(cloneTemplate(updated));
}

export function remove(id) {
  templates = templates.filter(t => t.id !== id);
  return delay(undefined);
}
