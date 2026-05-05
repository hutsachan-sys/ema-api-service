<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
  String ctx = request.getContextPath();
%>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Login</title>
  <link rel="preconnect" href="https://fonts.googleapis.com"/>
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin/>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&display=swap" rel="stylesheet"/>
  <link rel="stylesheet" href="<%= ctx %>/assets/login.css"/>
</head>
<body>
<main class="stage" id="stage"
      data-login-url="<%= ctx %>/api/auth/login"
      data-me-url="<%= ctx %>/api/auth/me">

  <div class="bg" aria-hidden="true"></div>
  <div class="fx" aria-hidden="true">
    <div class="grid"></div>
    <div class="sparkles"></div>
  </div>

  <section class="scene" aria-label="Login">
    <div class="card" id="card">
      <header class="card__head">
        <div class="brand">
          <div class="brand__mark" aria-hidden="true"></div>
          <div class="brand__text">
            <div class="brand__title">AMA</div>
            <div class="brand__sub">Sign in</div>
          </div>
        </div>

        <button class="iconbtn" type="button" id="bgBtn" aria-label="Change background" title="Background">
          <span class="icon" aria-hidden="true"></span>
        </button>
      </header>

      <form class="form" id="loginForm" autocomplete="on" novalidate>
        <label class="field">
          <span class="field__label">Company</span>
          <input class="field__input" name="companyName" id="companyName" type="text" inputmode="text"
                 autocomplete="organization" placeholder="Company name" required />
        </label>

        <label class="field">
          <span class="field__label">Username</span>
          <input class="field__input" name="username" id="username" type="text" inputmode="text"
                 autocomplete="username" placeholder="Username" required />
        </label>

        <label class="field">
          <span class="field__label">Password</span>
          <div class="field__row">
            <input class="field__input" name="password" id="password" type="password"
                   autocomplete="current-password" placeholder="Password" required />
            <button class="iconbtn iconbtn--inline" type="button" id="togglePw" aria-label="Show password" title="Show/Hide">
              <span class="eye" aria-hidden="true"></span>
            </button>
          </div>
        </label>

        <div class="meta">
          <label class="check">
            <input type="checkbox" id="remember" />
            <span>Remember me</span>
          </label>
          <a class="link" href="#" tabindex="-1">Forgot?</a>
        </div>

        <button class="btn" type="submit" id="submitBtn">
          <span class="btn__label" id="submitLabel">Sign in</span>
          <span class="btn__spinner" aria-hidden="true"></span>
        </button>

        <output class="status" id="status" role="status" aria-live="polite"></output>
      </form>

      <footer class="card__foot">
        <div class="foot__hint" id="hint"></div>
      </footer>

      <aside class="drawer" id="drawer" aria-label="Background settings" hidden>
        <div class="drawer__title">Background</div>
        <div class="drawer__row">
          <label class="smallbtn">
            <input class="file" type="file" id="bgFile" accept="image/*"/>
            <span>Upload image</span>
          </label>
          <button class="smallbtn smallbtn--ghost" type="button" id="bgReset">Reset</button>
        </div>
        <div class="drawer__row">
          <button class="swatch swatch--a" type="button" data-bg="preset-a" aria-label="Preset A"></button>
          <button class="swatch swatch--b" type="button" data-bg="preset-b" aria-label="Preset B"></button>
          <button class="swatch swatch--c" type="button" data-bg="preset-c" aria-label="Preset C"></button>
          <button class="swatch swatch--d" type="button" data-bg="preset-d" aria-label="Preset D"></button>
        </div>
      </aside>
    </div>
  </section>
</main>

<script src="<%= ctx %>/assets/login.js" defer></script>
</body>
</html>

