import { useContext, useEffect, useState } from "react";
import { AuthContext } from "react-oauth2-code-pkce";

const App = () => {

  const [message, setMessage] = useState("");
  const {logIn, logOut, token, tokenData} = useContext(AuthContext);

  useEffect(() => {
    if(token) {
      console.log("Token available:", token);
    }
  }, [token]);

  const fetchHome = async () => {
    const url = "http://localhost:8080/api/home";
    const response = await fetch(url, {
      method: "GET",
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "text/plain; charset=utf-8"
      }
    });

    if(response.ok) {
      const data = await response.text();
      console.log("Home data:", data);
      setMessage(data || "");
    } else {
      console.error("Error fetching home data:", response.statusText);
    }
  }

  return (
    <div>
      <h2>OAuth2 PKCE Demo</h2>
      {token ? (
        <button onClick={() => logOut()}>Log Out</button>
      ) : (
        <button onClick={() => logIn()}>Log In</button>
      )}

      <div>
        {token && (
        <div>
          <h3>Token: {token}</h3>
          <pre>Token Data: {JSON.stringify(tokenData, null, 2)}</pre>
          <button onClick={fetchHome}>Fetch Home Data</button>
          {message && <p>Message: {message}</p>}
        </div>
      )}
      </div>
    </div>
  )
}

export default App
