const els = {
  baseUrl: document.getElementById('baseUrl'),
  saveBaseUrl: document.getElementById('saveBaseUrl'),

  formTitle: document.getElementById('formTitle'),
  editPill: document.getElementById('editPill'),
  editId: document.getElementById('editId'),
  cancelEdit: document.getElementById('cancelEdit'),

  studentForm: document.getElementById('studentForm'),
  submitBtn: document.getElementById('submitBtn'),
  name: document.getElementById('name'),
  email: document.getElementById('email'),
  course: document.getElementById('course'),

  refresh: document.getElementById('refresh'),
  studentsTbody: document.getElementById('studentsTbody'),

  fetchId: document.getElementById('fetchId'),
  fetchBtn: document.getElementById('fetchBtn'),
  fetchResult: document.getElementById('fetchResult'),

  result: document.getElementById('result'),
};

let editingId = null;

function getBaseUrl() {
  return (els.baseUrl.value || '').trim().replace(/\/$/, '');
}

function setResult(obj) {
  els.result.textContent = typeof obj === 'string' ? obj : JSON.stringify(obj, null, 2);
}

async function api(path, options = {}) {
  const url = `${getBaseUrl()}${path}`;
  const res = await fetch(url, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  let data;
  const contentType = res.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    data = await res.json();
  } else {
    data = await res.text();
  }

  if (!res.ok) {
    const message = (data && data.message) ? data.message : `HTTP ${res.status}`;
    throw new Error(message);
  }

  return data;
}

function enterEditMode(student) {
  editingId = student.id;
  els.formTitle.textContent = 'Update Student';
  els.submitBtn.textContent = 'Update';

  els.editPill.hidden = false;
  els.cancelEdit.hidden = false;
  els.editId.textContent = String(student.id);

  els.name.value = student.name ?? '';
  els.email.value = student.email ?? '';
  els.course.value = student.course ?? '';
}

function exitEditMode() {
  editingId = null;
  els.formTitle.textContent = 'Create Student';
  els.submitBtn.textContent = 'Create';
  els.editPill.hidden = true;
  els.cancelEdit.hidden = true;
  els.editId.textContent = '-';

  els.studentForm.reset();
}

function renderStudents(students) {
  if (!students || students.length === 0) {
    els.studentsTbody.innerHTML = '<tr><td colspan="5" class="muted">No students found.</td></tr>';
    return;
  }

  els.studentsTbody.innerHTML = students.map(s => {
    const safe = (v) => String(v ?? '');
    return `
      <tr>
        <td>${safe(s.id)}</td>
        <td>${safe(s.name)}</td>
        <td>${safe(s.email)}</td>
        <td>${safe(s.course)}</td>
        <td>
          <div class="row">
            <button class="btn btn-secondary" data-action="edit" data-id="${safe(s.id)}">Edit</button>
            <button class="btn btn-danger" data-action="delete" data-id="${safe(s.id)}">Delete</button>
          </div>
        </td>
      </tr>
    `;
  }).join('');
}

async function refreshStudents() {
  try {
    const res = await api('/students');
    renderStudents(res.data);
    setResult(res);
  } catch (e) {
    setResult({ status: 'error', message: e.message });
  }
}

els.saveBaseUrl.addEventListener('click', () => {
  localStorage.setItem('studentCrud.baseUrl', getBaseUrl());
  setResult({ status: 'success', message: 'Saved base URL', baseUrl: getBaseUrl() });
});

els.cancelEdit.addEventListener('click', () => exitEditMode());

els.studentForm.addEventListener('submit', async (ev) => {
  ev.preventDefault();

  const payload = {
    name: els.name.value.trim(),
    email: els.email.value.trim(),
    course: els.course.value.trim(),
  };

  try {
    if (editingId == null) {
      const res = await api('/students', { method: 'POST', body: JSON.stringify(payload) });
      setResult(res);
      exitEditMode();
      await refreshStudents();
    } else {
      const res = await api(`/students/${editingId}`, { method: 'PUT', body: JSON.stringify(payload) });
      setResult(res);
      exitEditMode();
      await refreshStudents();
    }
  } catch (e) {
    setResult({ status: 'error', message: e.message });
  }
});

els.refresh.addEventListener('click', () => refreshStudents());

els.studentsTbody.addEventListener('click', async (ev) => {
  const btn = ev.target.closest('button');
  if (!btn) return;

  const action = btn.getAttribute('data-action');
  const id = btn.getAttribute('data-id');
  if (!action || !id) return;

  if (action === 'edit') {
    try {
      const res = await api(`/students/${id}`);
      setResult(res);
      enterEditMode(res.data);
    } catch (e) {
      setResult({ status: 'error', message: e.message });
    }
  }

  if (action === 'delete') {
    const ok = confirm(`Delete student id ${id}?`);
    if (!ok) return;

    try {
      const res = await api(`/students/${id}`, { method: 'DELETE' });
      setResult(res);
      if (editingId === Number(id)) exitEditMode();
      await refreshStudents();
    } catch (e) {
      setResult({ status: 'error', message: e.message });
    }
  }
});

els.fetchBtn.addEventListener('click', async () => {
  const id = String(els.fetchId.value || '').trim();
  if (!id) {
    els.fetchResult.textContent = '';
    setResult({ status: 'error', message: 'Enter an ID first' });
    return;
  }

  try {
    const res = await api(`/students/${id}`);
    els.fetchResult.textContent = JSON.stringify(res, null, 2);
    setResult(res);
  } catch (e) {
    els.fetchResult.textContent = JSON.stringify({ status: 'error', message: e.message }, null, 2);
    setResult({ status: 'error', message: e.message });
  }
});

// init
(function init() {
  const saved = localStorage.getItem('studentCrud.baseUrl');
  if (saved) els.baseUrl.value = saved;
  refreshStudents();
})();
