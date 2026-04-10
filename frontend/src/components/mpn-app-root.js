import { LitElement, html, css } from 'lit';
import { getLocalizeManager } from '@lion/ui/localize-no-side-effects.js';
import { loadDefaultFeedbackMessages } from '@lion/ui/validate-messages.js';
import { fetchAll, create, update, remove } from '../services/template-api-service.js';
import './mpn-template-list.js';
import './mpn-template-detail.js';
import './mpn-price-signal.js';

getLocalizeManager().locale = 'pl-PL';
loadDefaultFeedbackMessages();

class MpnAppRoot extends LitElement {
  static properties = {
    _templates: { state: true },
    _selectedId: { state: true },
    _loading: { state: true },
    _newDraft: { state: true },
    _error: { state: true },
  };

  static styles = css`
    :host {
      display: block;
      height: 100vh;

      --mpn-color-primary: #1a73e8;
      --mpn-color-danger: #d93025;
      --mpn-border-color: #dadce0;
      --mpn-selected-bg: #e8f0fe;
      --mpn-hover-bg: #f8f9fa;
      --mpn-spacing-sm: 0.5rem;
      --mpn-spacing-md: 1rem;
      --mpn-spacing-lg: 1.5rem;
      --mpn-radius: 4px;
    }

    .layout {
      display: grid;
      grid-template-columns: 280px 1fr;
      grid-template-rows: auto 1fr;
      height: 100%;
    }

    .layout__header {
      grid-column: 1 / -1;
    }

    .layout__list {
      border-right: 1px solid var(--mpn-border-color);
      overflow-y: auto;
    }

    .layout__detail {
      padding: var(--mpn-spacing-lg);
      overflow-y: auto;
    }

    .loading,
    .load-error {
      display: flex;
      align-items: center;
      justify-content: center;
      height: 100%;
      color: #5f6368;
    }

    .load-error {
      color: var(--mpn-color-danger);
    }

    .empty-state {
      color: #5f6368;
      margin-top: 4rem;
      text-align: center;
    }
  `;

  constructor() {
    super();
    this._templates = [];
    this._selectedId = null;
    this._loading = true;
    this._newDraft = null;
    this._error = null;
  }

  connectedCallback() {
    super.connectedCallback();
    this.addEventListener('mpn-template-select', this._onSelect);
    this.addEventListener('mpn-template-new', this._onNew);
    this.addEventListener('mpn-template-saved', this._onSaved);
    this.addEventListener('mpn-template-delete', this._onDelete);
    this._loadTemplates();
  }

  disconnectedCallback() {
    super.disconnectedCallback();
    this.removeEventListener('mpn-template-select', this._onSelect);
    this.removeEventListener('mpn-template-new', this._onNew);
    this.removeEventListener('mpn-template-saved', this._onSaved);
    this.removeEventListener('mpn-template-delete', this._onDelete);
  }

  async _loadTemplates() {
    this._loading = true;
    this._error = null;
    try {
      const templates = await fetchAll();
      this._templates = templates;
      if (templates.length > 0) {
        this._selectedId = templates[0].id;
      }
    } catch (e) {
      this._error = e.message;
    } finally {
      this._loading = false;
    }
  }

  _onSelect = (e) => {
    this._newDraft = null;
    this._selectedId = e.detail.templateId;
  };

  _onNew = () => {
    this._newDraft = {
      id: null,
      name: 'Nowy szablon',
      subject: 'Nowy szablon',
      body: '',
      active: true,
      recipients: [],
      rules: [],
    };
    this._selectedId = null;
  };

  _onSaved = async (e) => {
    const draft = e.detail.template;
    try {
      if (draft.id === null) {
        const saved = await create(draft);
        this._templates = [...this._templates, saved];
        this._selectedId = saved.id;
        this._newDraft = null;
      } else {
        const saved = await update(draft.id, draft);
        this._templates = this._templates.map(t => t.id === saved.id ? saved : t);
      }
    } catch (e) {
      alert(`Błąd zapisu: ${e.message}`);
    }
  };

  _onDelete = async (e) => {
    const id = e.detail.templateId;
    if (id === null) {
      this._newDraft = null;
      return;
    }
    try {
      await remove(id);
      const remaining = this._templates.filter(t => t.id !== id);
      this._templates = remaining;
      this._selectedId = remaining.length > 0 ? remaining[0].id : null;
    } catch (e) {
      alert(`Błąd usuwania: ${e.message}`);
    }
  };

  get _selectedTemplate() {
    if (this._newDraft && this._selectedId === null) return this._newDraft;
    return this._templates.find(t => t.id === this._selectedId) ?? null;
  }

  get _otherTemplateNames() {
    return this._templates
      .filter(t => t.id !== this._selectedId)
      .map(t => t.name);
  }

  render() {
    if (this._loading) {
      return html`<div class="loading">Ładowanie…</div>`;
    }
    if (this._error) {
      return html`<div class="load-error">Błąd ładowania: ${this._error}</div>`;
    }

    return html`
      <div class="layout">
        <header class="layout__header">
          <mpn-price-signal></mpn-price-signal>
        </header>
        <aside class="layout__list">
          <mpn-template-list
            .templates=${this._templates}
            .selectedId=${this._selectedId}
          ></mpn-template-list>
        </aside>
        <main class="layout__detail">
          ${this._selectedTemplate
            ? html`<mpn-template-detail .template=${this._selectedTemplate} .otherNames=${this._otherTemplateNames}></mpn-template-detail>`
            : html`<p class="empty-state">Wybierz szablon lub dodaj nowy.</p>`
          }
        </main>
      </div>
    `;
  }
}

customElements.define('mpn-app-root', MpnAppRoot);
