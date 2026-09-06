import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { AuthProvider } from 'react-oauth2-code-pkce'
import App from './App.jsx'
import { authConfig } from './config/auth.js'
import './index.css'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <AuthProvider authConfig={authConfig} loadingComponent={<div>Loading...</div>}>
      <App />
    </AuthProvider>
  </StrictMode>,
)
