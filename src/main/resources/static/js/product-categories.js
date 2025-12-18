(() => {
  console.log('[cat] script loaded');

  const searchInput = document.getElementById('categorySearch');
  const dropdown = document.getElementById('categoryDropdown');
  const hiddenInputsContainer = document.getElementById('categoryHiddenInputs');
  const tagsContainer = document.getElementById('categoryTagsContainer');

  if (!searchInput || !dropdown || !hiddenInputsContainer || !tagsContainer) {
    console.error('[cat] required elements missing', { searchInput, dropdown, hiddenInputsContainer, tagsContainer });
    return;
  }

  const selectedCategories = new Map();
  let searchResults = [];

  // Read preselected ids from data attribute (comma-separated)
  const preselected = (tagsContainer.getAttribute('data-selected-ids') || '').split(',').map(s => s.trim()).filter(Boolean);

  function addTag(id, name) {
    const idStr = String(id);
    if (selectedCategories.has(idStr)) return;
    selectedCategories.set(idStr, name);

    const tag = document.createElement('div');
    tag.className = 'category-tag';
    tag.setAttribute('data-category-id', id);
    tag.innerHTML = `
      <span class="category-tag-name">${name}</span>
      <button type="button" class="category-tag-remove" data-remove-id="${id}" title="Remove category">×</button>
    `;
    tagsContainer.appendChild(tag);

    const hidden = document.createElement('input');
    hidden.type = 'hidden';
    hidden.name = 'categoryIds';
    hidden.value = id;
    hidden.id = 'categoryInput_' + id;
    hiddenInputsContainer.appendChild(hidden);
  }

  function removeTag(id) {
    const idStr = String(id);
    selectedCategories.delete(idStr);
    const tag = tagsContainer.querySelector(`.category-tag[data-category-id="${idStr}"]`);
    if (tag) tag.remove();
    const hidden = document.getElementById('categoryInput_' + id);
    if (hidden) hidden.remove();
    renderDropdown(searchInput.value.trim().toLowerCase());
  }

  function renderDropdown(term) {
    dropdown.innerHTML = '';
    const normalized = term ? term.toLowerCase() : '';

    const filtered = searchResults.filter(c => {
      const idStr = String(c.id);
      if (selectedCategories.has(idStr)) return false;
      if (!normalized) return true;
      const t = (c.title || '').toLowerCase();
      const n = (c.name || '').toLowerCase();
      return t.includes(normalized) || n.includes(normalized);
    });

    if (!filtered.length) {
      dropdown.innerHTML = `<div class="category-dropdown-item no-results">No categories found</div>`;
      dropdown.style.display = 'block';
      dropdown.style.visibility = 'visible';
      return;
    }

    filtered.forEach(c => {
      const display = c.title && c.title.trim() !== '' ? c.title : c.name;
      const item = document.createElement('div');
      item.className = 'category-dropdown-item';
      item.textContent = display;
      item.addEventListener('click', () => {
        addTag(String(c.id), display);
        dropdown.style.display = 'none';
        dropdown.style.visibility = 'hidden';
        searchInput.value = '';
      });
      dropdown.appendChild(item);
    });

    dropdown.style.display = 'block';
    dropdown.style.visibility = 'visible';
  }

  function fetchCategories(term) {
    const current = term || '';
    console.log('[cat] fetch term:', current);
    fetch('/api/categories/search?term=' + encodeURIComponent(current), {
      headers: { 'Accept': 'application/json', 'X-Requested-With': 'XMLHttpRequest' }
    })
      .then(r => {
        console.log('[cat] response status:', r.status);
        return r.json();
      })
      .then(data => {
        searchResults = Array.isArray(data) ? data : [];
        console.log('[cat] results:', searchResults.length);
        // ensure preselected are added BEFORE rendering so they are filtered out of dropdown
        addExistingSelections(preselected);
        renderDropdown(current.toLowerCase());
      })
      .catch(err => console.error('[cat] fetch error', err));
  }

  // Add existing selections from current search results
  function addExistingSelections(ids) {
    ids.forEach(id => {
      const match = searchResults.find(c => String(c.id) === id);
      if (match && !selectedCategories.has(id)) {
        const display = match.title && match.title.trim() !== '' ? match.title : match.name;
        addTag(id, display);
      }
    });
  }

  // Initial fetch (all) then add preselected
  fetchCategories('');

  searchInput.addEventListener('input', () => {
    const term = searchInput.value.trim();
    fetchCategories(term);
  });

  searchInput.addEventListener('focus', () => {
    const term = searchInput.value.trim();
    fetchCategories(term);
  });

  document.addEventListener('click', (e) => {
    if (e.target && e.target.hasAttribute('data-remove-id')) {
      removeTag(e.target.getAttribute('data-remove-id'));
      return;
    }
    if (!dropdown.contains(e.target) && !searchInput.contains(e.target)) {
      dropdown.style.display = 'none';
      dropdown.style.visibility = 'hidden';
    }
  });
})();

