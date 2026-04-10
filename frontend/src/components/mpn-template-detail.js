import {css, html, LitElement} from 'lit';
import '@lion/ui/define/lion-input.js';
import '@lion/ui/define/lion-textarea.js';
import './mpn-recipient-list.js';
import './mpn-rule-list.js';
import {ITEM_OPERATORS, PRICE_OPERATORS} from "./constants.js";

class MpnTemplateDetail extends LitElement {
  static properties = {
    template: {type: Object},
    otherNames: {type: Array},
    _draft: {state: true},
    _errors: {state: true},
  };

  static styles = css`
      :host {
          display: block;
      }

      .form {
          max-width: 700px;
      }

      .field {
          margin-bottom: var(--mpn-spacing-lg);
      }

      .field label,
      .section-title {
          display: block;
          font-weight: 600;
          margin-bottom: var(--mpn-spacing-sm);
          font-size: 13px;
          text-transform: uppercase;
          letter-spacing: 0.04em;
          color: #5f6368;
      }

      .section {
          margin-bottom: var(--mpn-spacing-lg);
      }

      .hint {
          font-size: 12px;
          color: #80868b;
          margin-top: 4px;
      }

      .footer {
          display: flex;
          justify-content: flex-end;
          gap: var(--mpn-spacing-sm);
          padding-top: var(--mpn-spacing-md);
          border-top: 1px solid var(--mpn-border-color);
      }

      .btn {
          padding: 8px 20px;
          border: none;
          border-radius: var(--mpn-radius);
          cursor: pointer;
          font-size: 14px;
      }

      .btn-primary {
          background: var(--mpn-color-primary);
          color: #fff;
      }

      .btn-primary:hover {
          opacity: 0.9;
      }

      .btn-danger {
          background: transparent;
          color: var(--mpn-color-danger);
          border: 1px solid var(--mpn-color-danger);
      }

      .btn-danger:hover {
          background: #fce8e6;
      }

      .validation-errors {
          margin: 0 0 var(--mpn-spacing-md);
          padding: var(--mpn-spacing-sm) var(--mpn-spacing-md);
          background: #fce8e6;
          border: 1px solid var(--mpn-color-danger);
          border-radius: var(--mpn-radius);
          color: var(--mpn-color-danger);
          font-size: 13px;
          list-style: none;
      }

      .validation-errors li + li {
          margin-top: 4px;
      }
  `;

  constructor() {
    super();
    this.template = null;
    this.otherNames = [];
    this._draft = null;
    this._errors = [];
  }

  updated(changedProps) {
    if (changedProps.has('template') && this.template) {
      this._draft = {
        ...this.template,
        recipients: this.template.recipients.map(r => ({...r})),
        rules: this.template.rules.map(r => ({...r})),
      };
    }
  }

  _setDraft(key, value) {
    this._errors = [];
    this._draft = {...this._draft, [key]: value};
  }

  _validate() {
    const errors = [];
    if (!this._draft.name?.trim()) {
      errors.push('Szablon musi mieć tytuł.');
    } else if (this.otherNames?.includes(this._draft.name.trim())) {
      errors.push('Nazwa szablonu jest już zajęta.');
    }
    if (!this._draft.body?.trim()) errors.push('Szablon musi mieć treść wiadomości.');
    if (!this._draft.recipients?.length) {
      errors.push('Szablon musi mieć co najmniej jednego odbiorcę.');
    } else if (this._draft.recipients.some(r => r._emailValid === false || !r.email?.trim())) {
      errors.push('Każdy odbiorca musi mieć poprawny adres e-mail.');
    }
    if (this._draft.rules?.length >= 2) {
      const itemTypeCount = this._draft.rules.filter(r => ITEM_OPERATORS.has(r.operator)).length;
      if (itemTypeCount !== 1) {
        errors.push(`Szablon musi mieć dokładnie jedną regułę typu "Item is ...", znaleziono: ${itemTypeCount}.`);
      }
      const priceTypeCount = this._draft.rules.filter(r => PRICE_OPERATORS.has(r.operator)).length;
      if (priceTypeCount < 1) {
        errors.push(`Szablon musi mieć przynajmniej jedną regułę typu "Price is ...", znaleziono: ${priceTypeCount}.`);
      }
    } else {
      errors.push('Szablon musi mieć co najmniej 2 reguły (jedną "Item is" i jedną "Price is ...").');
    }
    return errors;
  }

  _onSave(e) {
    e.preventDefault();
    const errors = this._validate();
    if (errors.length) {
      this._errors = errors;
      return;
    }
    this._errors = [];
    const cleanDraft = {
      ...this._draft,
      recipients: this._draft.recipients.map(({ _emailValid, ...r }) => r),
    };
    this.dispatchEvent(new CustomEvent('mpn-template-saved', {
      detail: {template: cleanDraft},
      bubbles: true,
      composed: true,
    }));
  }

  _onDelete() {
    this.dispatchEvent(new CustomEvent('mpn-template-delete', {
      detail: {templateId: this._draft.id},
      bubbles: true,
      composed: true,
    }));
  }

  _onTitleChange(e) {
    this._errors = [];
    const value = e.target.modelValue;
    this._draft = {...this._draft, name: value, subject: value};
  }

  render() {
    if (!this._draft) return html``;

    return html`
      <form class="form" @submit=${this._onSave}>
        <div class="field">
          <label>Tytuł</label>
          <lion-input
              .modelValue=${this._draft.subject}
              @model-value-changed=${this._onTitleChange}
          ></lion-input>
        </div>

        <div class="section">
          <div class="section-title">Odbiorcy</div>
          <mpn-recipient-list
              .recipients=${this._draft.recipients}
              @mpn-recipients-changed=${e => this._setDraft('recipients', e.detail.recipients)}
          ></mpn-recipient-list>
        </div>

        <div class="field">
          <label>Treść</label>
          <lion-textarea
              .modelValue=${this._draft.body}
              @model-value-changed=${e => this._setDraft('body', e.target.modelValue)}
          ></lion-textarea>
          <p class="hint">Dostępne zmienne: {{itemType}}, {{price}}</p>
        </div>

        <div class="section">
          <div class="section-title">Reguły wysyłki</div>
          <mpn-rule-list
              .rules=${this._draft.rules}
              @mpn-rules-changed=${e => this._setDraft('rules', e.detail.rules)}
          ></mpn-rule-list>
        </div>

        ${this._errors.length ? html`
          <ul class="validation-errors">
            ${this._errors.map(err => html`
              <li>${err}</li>`)}
          </ul>
        ` : ''}

        <div class="footer">
          <button type="button" class="btn btn-danger" @click=${this._onDelete}>Usuń szablon</button>
          <button type="submit" class="btn btn-primary">Zapisz</button>
        </div>
      </form>
    `;
  }
}

customElements.define('mpn-template-detail', MpnTemplateDetail);
