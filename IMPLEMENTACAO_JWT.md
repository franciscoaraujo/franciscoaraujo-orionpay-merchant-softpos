# Implementação de Autenticação JWT - OrionPay Merchant SoftPOS

## ✅ Alterações Realizadas

### 1. **Camada de Configuração (ApiConfig.kt)**
- ✅ Credenciais atualizadas para: `admin@orionpay.com.br / Admin@123456`
- ✅ Endpoints mantidos com padrão `/api/auth/login` e `/api/v1/transactions/authorize`
- ✅ Base URL configurável: `http://192.168.15.187:8080`

### 2. **Modelo de Domínio (TransactionDomain.kt)**
- ✅ Adicionado campo `installments: Int = 1` para suportar transações parceladas

### 3. **Adaptador de Gateway (HttpPaymentGatewayAdapter.kt)**
- ✅ **Removido** `merchantId` do corpo da requisição (será extraído do JWT)
- ✅ **Removido** header `X-Merchant-Id` (não necessário com JWT)
- ✅ **Adicionado** campo `installments` ao JSON da transação
- ✅ **Mantido** header `Authorization: Bearer <TOKEN>` para autenticação
- ✅ **Mantido** header `X-Idempotency-Key` para idempotência

### 4. **Interfaces de API (Retrofit)**
- ✅ Dashboard: `GET /api/v1/dashboard/summary` (sem merchantId)
- ✅ Settlements: `GET /api/v1/settlements/schedule` (sem merchantId)
- ✅ Withdrawals: `POST /api/v1/merchants/withdrawals` (sem merchantId)

### 5. **Interceptor e Authenticator (OkHttp)**
- ✅ `AuthInterceptor`: Injeta automaticamente `Authorization: Bearer <TOKEN>` em requisições `/api/v1/`
- ✅ `AuthAuthenticator`: Implementa Silent Refresh usando `refreshToken` em caso de 401

### 6. **Persistência de Tokens**
- ✅ `TokenManager`: Usa `EncryptedSharedPreferences` para armazenar tokens com segurança

### 7. **UI State e Telas**
- ✅ `TransactionUiState`: Adicionado campo `installments`
- ✅ `TransactionScreen`: Adicionado campo `installments` com valor padrão 1
- ✅ `NetworkLegacy.kt`: Função `buildTxPayload` atualizada com suporte a `installments`
- ✅ `DiagnosticActivity`: Chamada de `buildTxPayload` atualizada

---

## 🔑 Problema: Erro 401 "Bad Credentials"

### Causa Provável
As credenciais `admin@orionpay.com.br / Admin@123456` podem não estar cadastradas no backend.

### Soluções Sugeridas

#### **Opção 1: Verificar Credenciais Corretas**
Confirme com o time de backend qual é a credencial correta do lojista de teste cadastrado.

#### **Opção 2: Sugerir Credenciais Comuns de Teste**
Se o backend ainda não tem usuário cadastrado, sugerir:

```
Email: admin@orionpay.com.br
Senha: Admin@123456

OU

Email: merchant@test.orionpay.com.br
Senha: MerchantTest@2024

OU

Email: teste@orionpay.com.br
Senha: Teste@123456
```

#### **Opção 3: Verificar Encoding da Senha**
O backend pode estar esperando uma senha com hash específico. Certifique-se que está usando:
- **Algoritmo**: BCrypt, Argon2 ou similar padrão
- **Caracteres especiais**: A senha deve conter maiúsculas, minúsculas, números e símbolos

---

## 📡 Fluxo de Autenticação JWT

```
1. App faz POST /api/auth/login com credenciais
2. Backend valida e retorna:
   {
     "accessToken": "eyJhbGc...",
     "refreshToken": "eyJhbGc..."
   }

3. TokenManager salva tokens em EncryptedSharedPreferences

4. Para cada requisição /api/v1/:
   - AuthInterceptor adiciona: Authorization: Bearer <accessToken>
   - Backend extrai merchantId do JWT (sem passar na URL/Body)

5. Se token expirar (401):
   - AuthAuthenticator faz POST /api/auth/refresh com refreshToken
   - Obtém novo accessToken
   - Retenta a requisição original
```

---

## 💰 JSON da Transação (Autorizado)

```json
{
  "amount": 1000.00,
  "productType": "CREDIT_PARCELADO",
  "installments": 10,
  "terminalSn": "OP-TERMINAL-9988",
  "externalReference": "TEST-LIQUIDACAO-001",
  "entryMode": "CONTACTLESS",
  "cardBrand": "MASTERCARD",
  "cardHolderName": "JOAO DA SILVA TESTE",
  "cardNumber": "5522881144332211",
  "expirationDate": "12/29",
  "cvv": "123",
  "currencyCode": "986",
  "countryCode": "076",
  "transactionDate": "2026-04-08T14:53:55Z",
  "applicationCryptogram": "9F26084E6D2B1A",
  "atc": "0001"
}
```

**Nota**: `merchantId` NÃO está mais no payload (extraído do JWT)

---

## 🧪 Testes Recomendados

1. **Teste de Login**
   ```kotlin
   // Log esperado:
   // Token obtido e salvo com sucesso
   // ✅ accessToken: eyJhbGc...
   // ✅ refreshToken: eyJhbGc...
   ```

2. **Teste de Dashboard**
   ```kotlin
   GET http://192.168.15.187:8080/api/v1/dashboard/summary
   Header: Authorization: Bearer <accessToken>
   // Espera: 200 OK com dados do lojista
   ```

3. **Teste de Transação**
   ```kotlin
   POST http://192.168.15.187:8080/api/v1/transactions/authorize
   Body: JSON acima
   Header: Authorization: Bearer <accessToken>
   // Espera: 200 OK ou erro específico
   ```

4. **Teste de Refresh**
   ```kotlin
   POST http://192.168.15.187:8080/api/auth/refresh
   Body: { "refreshToken": "eyJhbGc..." }
   // Espera: 200 OK com novo accessToken
   ```

---

## 📋 Checklist de Verificação

- [ ] Backend está rodando em `http://192.168.15.187:8080`
- [ ] Credenciais do lojista estão cadastradas no banco de dados
- [ ] Endpoint `/api/auth/login` está operacional
- [ ] Endpoint `/api/v1/transactions/authorize` está operacional
- [ ] JWT é assinado e validado corretamente
- [ ] RefreshToken está implementado no backend
- [ ] CORS está configurado (se necessário)
- [ ] Logs de autenticação mostram sucesso

---

## 🐛 Próximos Passos para Debug

1. **Verificar logs do backend**:
   ```
   POST /api/auth/login
   Email: admin@orionpay.com.br
   Senha: Admin@123456
   Response: 401 Unauthorized
   ```

2. **Testar com Postman/Insomnia**:
   ```bash
   curl -X POST http://192.168.15.187:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"email":"admin@orionpay.com.br","password":"Admin@123456"}'
   ```

3. **Verificar base de dados do backend**:
   - Usuário `admin@orionpay.com.br` existe?
   - Senha está correta?
   - Merchant associado ao usuário está ativo?

---

## 📝 Notas Importantes

- ✅ Nenhuma alteração de layout foi realizada
- ✅ Apenas alterações de conexão (JWT, headers, payload)
- ✅ `merchantId` permanece na UI para referência visual
- ✅ Tokens são criptografados em repouso
- ✅ Suporta parcelamento automático via `installments`


