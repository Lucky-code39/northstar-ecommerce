// In local Vite development, password recovery remains enabled by default.
// Production builds must explicitly set VITE_ENABLE_PASSWORD_RESET=true to enable it.
const configuredPasswordReset = import.meta.env.VITE_ENABLE_PASSWORD_RESET;

export const passwordResetEnabled =
  configuredPasswordReset === "true" ||
  (configuredPasswordReset == null && import.meta.env.DEV);
