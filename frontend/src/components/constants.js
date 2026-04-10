export const ITEM_OPERATORS = new Set(['ITEM_IS', 'ITEM_IS_NOT']);
export const PRICE_OPERATORS = new Set(['PRICE_EQUAL', 'PRICE_GTE', 'PRICE_GT', 'PRICE_LTE', 'PRICE_LT']);

export const OPERATOR_LABELS = [
  {value: 'ITEM_IS', label: 'Item is'},
  {value: 'ITEM_IS_NOT', label: 'Item is not'},
  {value: 'PRICE_EQUAL', label: 'Price is equal to'},
  {value: 'PRICE_GTE', label: 'Price is greater than or equal to'},
  {value: 'PRICE_GT', label: 'Price is greater than'},
  {value: 'PRICE_LTE', label: 'Price is less than or equal to'},
  {value: 'PRICE_LT', label: 'Price is less than'},
];
