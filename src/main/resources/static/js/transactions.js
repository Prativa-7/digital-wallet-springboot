guard('ROLE_USER', 'ROLE_MERCHANT');
const reload = pagedTable(() => ({
  ...($('#type').value && { type: $('#type').value }),
  ...($('#state').value && { status: $('#state').value }),
}));
$('#type').onchange = reload;
$('#state').onchange = reload;
