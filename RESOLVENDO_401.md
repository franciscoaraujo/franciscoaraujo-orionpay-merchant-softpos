# 🔴 RESOLVENDO ERRO 401: "Bad Credentials"

## Status Atual
```
Login falhou (401): {"status":401,"error":"Unauthorized","message":"Bad credentials"}
```

Isso significa que as credenciais enviadas **não conferem com o banco de dados do backend**.

---

## 📋 Passos para Resolver

### Passo 1: Testar o Backend com `curl`

Abra um terminal (PowerShell/CMD) e execute:

```powershell
curl -X POST http://192.168.15.187:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{"email":"admin@orionpay.com.br","password":"Admin@123456"}'
```

**Se receber 401**, significa que essa credencial não existe. Passe para o Passo 2.

---

### Passo 2: Descobrir as Credenciais Corretas

**Com o time de Backend**, obtenha:
- ✅ Email do lojista de teste
- ✅ Senha do lojista de teste
- ✅ Confirmar que o usuário está **ATIVO** no banco de dados

---

### Passo 3: Atualizar `ApiConfig.kt`

Após descobrir as credenciais corretas, edite:

**Caminho**: `app/src/main/java/orionpay/maquinha_simulate/config/ApiConfig.kt`

```kotlin
// Credenciais de Autenticação
const val AUTH_EMAIL = "NOVO_EMAIL_CORRETO"
const val AUTH_PASSWORD = "NOVA_SENHA_CORRETA"
```

---

### Passo 4: Recompilar o App

```bash
./gradlew build
```

Ou use **Build → Rebuild Project** no Android Studio.

---

### Passo 5: Testar Novamente

Execute a transação de teste. Você deve ver nos logs:

```
✅ Token obtido e salvo com sucesso
   AccessToken: eyJhbGc...
   RefreshToken: eyJhbGc...
```

---

## 🧪 Alternativas de Credenciais para Testar

Se não souber as credenciais exatas, teste estas em ordem:

### Opção 1 (Padrão)
```kotlin
const val AUTH_EMAIL = "admin@orionpay.com.br"
const val AUTH_PASSWORD = "Admin@123456"
```

### Opção 2
```kotlin
const val AUTH_EMAIL = "merchant@orionpay.com.br"
const val AUTH_PASSWORD = "Merchant@123456"
```

### Opção 3
```kotlin
const val AUTH_EMAIL = "test@orionpay.com.br"
const val AUTH_PASSWORD = "Test@123456"
```

### Opção 4
```kotlin
const val AUTH_EMAIL = "admin@orionpay.com.br"
const val AUTH_PASSWORD = "password123"
```

### Opção 5
```kotlin
const val AUTH_EMAIL = "admin@orionpay.com.br"
const val AUTH_PASSWORD = "123456"
```

Para cada opção, **recompile o app** e teste.

---

## 🔍 Verificações Complementares

### 1. Verificar se Backend está Online

```powershell
curl -v http://192.168.15.187:8080/api/auth/login
```

**Esperado**: Resposta (mesmo que 405 Method Not Allowed)
**Se TimeOut**: Backend não está acessível

### 2. Verificar Formato de Resposta

O backend pode retornar os tokens com nomes diferentes:

```json
{
  "accessToken": "...",    // ✅ Esperado
  "refreshToken": "..."    // ✅ Esperado
}
```

Se retornar com nomes diferentes, avise para que possamos atualizar o `LoginResponse` no código.

### 3. Verificar se Campo é "email" ou "username"

Alguns backends esperam `username`:

```powershell
curl -X POST http://192.168.15.187:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{"username":"admin@orionpay.com.br","password":"Admin@123456"}'
```

Se funcionar, precisaremos ajustar `LoginRequest` para usar `username`.

---

## 📡 Fluxo JWT Esperado (Após Sucesso)

```
App                          Backend
 │                              │
 ├─ POST /api/auth/login ──────>│
 │  {email, password}           │
 │                              ├─ Valida credenciais
 │                              ├─ Gera JWT
 │<─ 200 OK ────────────────────┤
 │  {accessToken, refreshToken} │
 │                              │
 ├─ GET /api/v1/dashboard ────>│
 │  Header: Authorization: Bearer accessToken
 │                              ├─ Extrai merchantId do JWT
 │                              ├─ Valida permissões
 │<─ 200 OK ────────────────────┤
 │  {totalSales, ...}           │
```

---

## 🆘 Se Ainda Não Funcionar

### 1. Verificar Logs do Backend

Peça ao time de backend para enviar logs de:
- Tentativa de login com email `admin@orionpay.com.br`
- Resposta: Por que foi rejeitado?

### 2. Verificar Banco de Dados

```sql
-- Verifique se o usuário existe:
SELECT * FROM merchants WHERE email = 'admin@orionpay.com.br';

-- Ou
SELECT * FROM users WHERE email = 'admin@orionpay.com.br';
```

### 3. Testar em Postman

1. Crie uma requisição POST
2. URL: `http://192.168.15.187:8080/api/auth/login`
3. Body (raw JSON):
```json
{
  "email": "admin@orionpay.com.br",
  "password": "Admin@123456"
}
```
4. Envie e veja a resposta exata

---

## ✅ Checklist Final

- [ ] Backend está rodando em `http://192.168.15.187:8080`
- [ ] Credenciais corretas foram obtidas com o time de backend
- [ ] `ApiConfig.kt` foi atualizado com as credenciais corretas
- [ ] App foi recompilado (`./gradlew build`)
- [ ] Testei via curl e funcionou
- [ ] Testei no app e recebi token com sucesso

---

## 📞 Contato com Backend

**Quando contactar backend:**
- ❌ Erro 401 persiste com múltiplas credenciais
- ❌ Não sabe qual é a credencial de teste
- ❌ Backend retorna tokens com nomes diferentes
- ❌ Endpoint está em local diferente

**Informações para solicitar:**
```
Olá, estou integrando um app Android com a API OrionPay.
Preciso das seguintes informações:

1. Qual é o email/senha do lojista de teste?
2. Onde está o endpoint de login? (/api/auth/login, /api/login, /login ?)
3. O campo de email é "email" ou "username"?
4. Os tokens são "accessToken" e "refreshToken" ou nomes diferentes?
5. O merchant é identificado automaticamente pelo JWT?
6. Qual é o merchantId associado ao usuário de teste?
```


