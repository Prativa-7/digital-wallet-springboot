guard('ROLE_ADMIN');
async function load() {
  try {
    const wallets = await apiRequest('/api/admin/wallets');
    $('#rows').replaceChildren(...wallets.map((w) => {
      const next = w.status === 'ACTIVE' ? 'FROZEN' : 'ACTIVE';
      const button = document.createElement('button');
      button.textContent = next === 'FROZEN' ? 'Freeze' : 'Activate';
      button.onclick = async () => {
        button.disabled = true;
        try {
          await apiRequest(`/api/admin/wallets/${w.id}/status`, 'PATCH', { status: next });
          show(`Wallet ${w.id} is now ${next}`, true);
          await load();
        } catch (e) { show(e.message); button.disabled = false; }
      };
      return row([w.id, w.ownerName, w.email, w.role, money(w.balance), badge(w.status), button]);
    }));
  } catch (e) { show(e.message); }
}
load();
