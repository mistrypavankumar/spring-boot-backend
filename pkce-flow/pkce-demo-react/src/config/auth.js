export const authConfig = {
  clientId: 'oauth2-pkce-demo',
  authorizationEndpoint: 'http://localhost:8899/realms/oauth2-demo/protocol/openid-connect/auth',
  tokenEndpoint: 'http://localhost:8899/realms/oauth2-demo/protocol/openid-connect/token',
  redirectUri: 'http://localhost:5173',
  scopes: ['openid profile email offline_access'],
  onRefreshTokenExpires: (event) => event.logIn()
}
