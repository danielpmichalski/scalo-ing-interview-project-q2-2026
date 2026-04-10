import { LitElement, html, css } from 'lit';
import './mpn-rule-row.js';

class MpnRuleList extends LitElement {
  static properties = {
    rules: { type: Array },
  };

  static styles = css`
    :host {
      display: block;
    }

    .add-btn {
      margin-top: var(--mpn-spacing-sm);
      padding: 5px 12px;
      background: transparent;
      color: var(--mpn-color-primary);
      border: 1px solid var(--mpn-color-primary);
      border-radius: var(--mpn-radius);
      cursor: pointer;
      font-size: 13px;
    }

    .add-btn:hover {
      background: var(--mpn-selected-bg);
    }

    .empty {
      font-size: 13px;
      color: #80868b;
      margin-bottom: var(--mpn-spacing-sm);
    }
  `;

  constructor() {
    super();
    this.rules = [];
  }

  _emit(rules) {
    this.dispatchEvent(new CustomEvent('mpn-rules-changed', {
      detail: { rules },
      bubbles: true,
      composed: true,
    }));
  }

  _onAdd() {
    this._emit([...this.rules, { id: crypto.randomUUID(), operator: 'ITEM_IS', operand: 'gold' }]);
  }

  _onChanged(index, rule) {
    this._emit(this.rules.map((r, i) => i === index ? rule : r));
  }

  _onRemoved(index) {
    this._emit(this.rules.filter((_, i) => i !== index));
  }

  render() {
    return html`
      ${this.rules.length === 0
        ? html`<p class="empty">Dodaj co najmniej 2 reguły (jedną „Item is" i jedną „Price is …").</p>`
        : this.rules.map((r, i) => html`
            <mpn-rule-row
              .rule=${r}
              @mpn-rule-changed=${e => this._onChanged(i, e.detail.rule)}
              @mpn-rule-removed=${() => this._onRemoved(i)}
            ></mpn-rule-row>
          `)
      }
      <button type="button" class="add-btn" @click=${this._onAdd}>Dodaj</button>
    `;
  }
}

customElements.define('mpn-rule-list', MpnRuleList);
