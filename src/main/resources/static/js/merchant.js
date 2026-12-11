guard('ROLE_MERCHANT');
loadBalance()
  .then((w) => pagedTable(() => ({ type: 'MERCHANT_PAYMENT' }), (t) => t.receiverWalletId === w.id))
  .catch((e) => show(e.message));
