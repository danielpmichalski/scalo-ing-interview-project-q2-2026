import { LitElement, html, css } from 'lit';
import '@lion/ui/define/lion-input.js';

const ITEM_OPERATORS = new Set(['ITEM_IS', 'ITEM_IS_NOT']);

const OPERATOR_LABELS = [
  { value: 'ITEM_IS',     label: 'Item is' },
  { value: 'ITEM_IS_NOT', label: 'Item is not' },
  { value: 'PRICE_EQUAL', label: 'Price is equal to' },
  { value: 'PRICE_GTE',   label: 'Price is greater than or equal to' },
  { value: 'PRICE_GT',    label: 'Price is greater than' },
  { value: 'PRICE_LTE',   label: 'Price is less than or equal to' },
  { value: 'PRICE_LT',    label: 'Price is less than' },
];

class MpnRuleRow extends LitElement {
  static properties = {
    rule: { type: Object },
  };

  static styles = css`
    :host {
      display: block;
      margin-bottom: var(--mpn-spacing-sm);
    }

    .row {
      display: flex;
      align-items: center;
      gap: var(--mpn-spacing-sm);
      flex-wrap: wrap;
    }

    select {
      padding: 6px 8px;
      border: 1px solid var(--mpn-border-color);
      border-radius: var(--mpn-radius);
      font-size: 13px;
      background: #fff;
      cursor: pointer;
    }

    select:focus {
      outline: 2px solid var(--mpn-color-primary);
      outline-offset: 1px;
    }

    .operand-input {
      width: 120px;
      padding: 6px 8px;
      border: 1px solid var(--mpn-border-color);
      border-radius: var(--mpn-radius);
      font-size: 13px;
    }

    .operand-input:focus {
      outline: 2px solid var(--mpn-color-primary);
      outline-offset: 1px;
    }

    .remove-btn {
      padding: 5px 10px;
      background: transparent;
      color: var(--mpn-color-danger);
      border: 1px solid var(--mpn-color-danger);
      border-radius: var(--mpn-radius);
      cursor: pointer;
      font-size: 13px;
      white-space: nowrap;
    }

    .remove-btn:hover {
      background: #fce8e6;
    }
  `;

  constructor() {
    super();
    this.rule = null;
  }

  get _isItemOperator() {
    return ITEM_OPERATORS.has(this.rule?.operator);
  }

  _emitChange(changes) {
    this.dispatchEvent(new CustomEvent('mpn-rule-changed', {
      detail: { rule: { ...this.rule, ...changes } },
      bubbles: false,
    }));
  }

  _onOperatorChange(e) {
    const newOperator = e.target.value;
    const wasItem = this._isItemOperator;
    const willBeItem = ITEM_OPERATORS.has(newOperator);
    const newOperand = (wasItem === willBeItem)
      ? this.rule.operand
      : (willBeItem ? 'gold' : '0.00');
    this._emitChange({ operator: newOperator, operand: newOperand });
  }

  _onItemOperandChange(e) {
    this._emitChange({ operand: e.target.value });
  }

  _onPriceOperandChange(e) {
    const raw = parseFloat(e.target.value);
    if (!isNaN(raw)) {
      const snapped = (Math.floor(raw * 100) / 100).toFixed(2);
      e.target.value = snapped;
      this._emitChange({ operand: snapped });
    } else {
      this._emitChange({ operand: e.target.value });
    }
  }

  _onRemove() {
    this.dispatchEvent(new CustomEvent('mpn-rule-removed', { bubbles: false }));
  }

  render() {
    if (!this.rule) return html``;

    return html`
      <div class="row">
        <select .value=${this.rule.operator} @change=${this._onOperatorChange}>
          ${OPERATOR_LABELS.map(({ value, label }) => html`
            <option value=${value} ?selected=${this.rule.operator === value}>${label}</option>
          `)}
        </select>

        ${this._isItemOperator
          ? html`
              <select .value=${this.rule.operand} @change=${this._onItemOperandChange}>
                <option value="gold"     ?selected=${this.rule.operand === 'gold'}>gold</option>
                <option value="silver"   ?selected=${this.rule.operand === 'silver'}>silver</option>
                <option value="platinum" ?selected=${this.rule.operand === 'platinum'}>platinum</option>
              </select>
            `
          : html`
              <input
                class="operand-input"
                type="number"
                step="0.01"
                min="0"
                .value=${this.rule.operand}
                @change=${this._onPriceOperandChange}
              />
            `
        }

        <button type="button" class="remove-btn" @click=${this._onRemove}>Usuń</button>
      </div>
    `;
  }
}

customElements.define('mpn-rule-row', MpnRuleRow);
