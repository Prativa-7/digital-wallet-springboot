if (user && localStorage.getItem('token')) location.replace(home(user.role));
let registering = false;
function setTab(reg) {
  registering = reg;
  document.querySelectorAll('.reg').forEach((el) => { el.hidden = !reg; });
  $('[name=fullName]').required = reg;
  $('[name=password]').minLength = reg ? 8 : 0;
  $('#regTab').className = reg ? 'on' : '';
  $('#loginTab').className = reg ? '' : 'on';
  $('#submit').textContent = reg ? 'Create account' : 'Login';
  show('');
}
$('#loginTab').onclick = () => setTab(false);
$('#regTab').onclick = () => setTab(true);
$('#authForm').onsubmit = async (event) => {
  event.preventDefault();
  const { fullName, email, password, role } = Object.fromEntries(new FormData(event.target));
  $('#submit').disabled = true;
  try {
    const { token, ...profile } = await apiRequest(`/api/auth/${registering ? 'register' : 'login'}`, 'POST',
      registering ? { fullName, email, password, role } : { email, password });
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(profile));
    location.replace(home(profile.role));
  } catch (e) { show(e.message); }
  $('#submit').disabled = false;
};
