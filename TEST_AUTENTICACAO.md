# Script de Teste - Autenticação OrionPay

Teste o endpoint de login com diferentes credenciais:

## Teste 1: Credenciais Atuais
```bash
curl -X POST http://192.168.15.187:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@orionpay.com.br","password":"Admin@123456"}'
```

## Teste 2: Credenciais Alternativas (Merchant)
```bash
curl -X POST http://192.168.15.187:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"merchant@orionpay.com.br","password":"Merchant@123456"}'
```

## Teste 3: Credenciais Alternativas (Test)
```bash
curl -X POST http://192.168.15.187:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@orionpay.com.br","password":"Test@123456"}'
```

## Teste 4: Verificar Disponibilidade do Backend
```bash
curl -v http://192.168.15.187:8080/api/auth/login
```

## Teste 5: Com JSON alternativo
```bash
curl -X POST http://192.168.15.187:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin@orionpay.com.br","password":"Admin@123456"}'
```

---

## Resultado Esperado (Sucesso - 200 OK)
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

## Resultado Atual (Erro - 401)
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Bad credentials",
  "timestamp": "2026-04-08T15:08:56.3586037"
}
```

---

## Possíveis Causas

1. **Usuário não existe no banco de dados**
   - Verifique se há um usuário cadastrado com esse email

2. **Senha está incorreta**
   - Confirme a senha com a documentação do backend
   - Verifique se há caracteres especiais ou encoding diferente

3. **Campo de email tem nome diferente**
   - O backend pode esperar "username" em vez de "email"
   - Ou pode esperar os dois campos

4. **Formato de resposta diferente**
   - O backend pode retornar os tokens com nomes diferentes
   - Exemplo: "token" em vez de "accessToken"

5. **Endpoint diferente**
   - O endpoint pode estar em `/api/login` (sem `/auth/`)
   - Ou em `/login`

---

## Próximos Passos

1. Execute um dos testes acima via `curl` ou Postman
2. Verifique a resposta exata do backend
3. Se encontrar as credenciais corretas, atualize `ApiConfig.kt`:
   ```kotlin
   const val AUTH_EMAIL = "NOVO_EMAIL"
   const val AUTH_PASSWORD = "NOVA_SENHA"
   ```
4. Recompile o app e teste novamente


