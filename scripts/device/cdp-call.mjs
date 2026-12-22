const [, , method, params = '{}', port = '9222'] = process.argv;

const targets = await (await fetch(`http://localhost:${port}/json`)).json();
const socket = new WebSocket(targets[0].webSocketDebuggerUrl);
const timeout = setTimeout(() => {
  console.log('no response in 5s');
  process.exit(0);
}, 5000);

socket.onopen = () => socket.send(JSON.stringify({ id: 1, method, params: JSON.parse(params) }));
socket.onmessage = message => {
  const reply = JSON.parse(message.data);
  if (reply.id !== 1) return;
  clearTimeout(timeout);
  console.log(JSON.stringify(reply).slice(0, 300));
  process.exit(0);
};
