import { LitElement, html, css } from 'lit';
import './mpn-template-list-item.js';

class MpnTemplateList extends LitElement {
  static properties = {
    templates: { type: Array },
    selectedId: { type: String },
  };

  static styles = css`
    :host {
      display: block;
    }

    .header {
      padding: var(--mpn-spacing-md);
      border-bottom: 1px solid var(--mpn-border-color);
    }

    .add-btn {
      padding: 6px 12px;
      background: var(--mpn-color-primary);
      color: #fff;
      border: none;
      border-radius: var(--mpn-radius);
      cursor: pointer;
      font-size: 13px;
    }

    .add-btn:hover {
      opacity: 0.9;
    }

    ul {
      list-style: none;
      margin: 0;
      padding: 0;
    }
  `;

  constructor() {
    super();
    this.templates = [];
    this.selectedId = null;
  }

  _onAddNew() {
    this.dispatchEvent(new CustomEvent('mpn-template-new', {
      bubbles: true,
      composed: true,
    }));
  }

  render() {
    return html`
      <div class="header">
        <button class="add-btn" @click=${this._onAddNew}>Dodaj nowy</button>
      </div>
      <ul>
        ${this.templates.map(t => html`
          <mpn-template-list-item
            .template=${t}
            ?selected=${t.id === this.selectedId}
          ></mpn-template-list-item>
        `)}
      </ul>
    `;
  }
}

customElements.define('mpn-template-list', MpnTemplateList);
