import { app } from './app.js';

const port = Number(process.env.PORT || 8080);
const server = app.listen(port, error => {
  // Express 5 passes listen errors to this callback instead of throwing.
  if (error) {
    console.error(`DriveNext failed to listen on port ${port}: ${error.code || error.message}`);
    if (error.code === 'EADDRINUSE') {
      console.error(`Port ${port} is already in use. Stop the conflicting service before restarting DriveNext.`);
      if (process.platform === 'win32') console.error(`Check with: netstat -ano | findstr :${port}`);
    }
    process.exitCode = 1;
    return;
  }
  console.log(`DriveNext listening on port ${port}`);
});
for (const signal of ['SIGTERM', 'SIGINT']) {
  process.once(signal, () => server.close(() => process.exit(0)));
}
