guard('ROLE_USER');
loadBalance().catch((e) => show(e.message));
function wire(id, path, success) {
  $(id).onsubmit = async (event) => {
    event.preventDefault();
    const form = event.target, button = form.querySelector('button');
    const body = Object.fromEntries(new FormData(form));
    button.disabled = true;
    try {
      await apiRequest(path, 'POST', body, { 'Idempotency-Key': crypto.randomUUID() });
      form.reset();
      show(success, true);
      await loadBalance();
    } catch (e) { show(e.message); }
    button.disabled = false;
  };
}
wire('#topup', '/api/wallets/top-up', 'Funds loaded');
wire('#transfer', '/api/wallets/transfer', 'Money sent');
