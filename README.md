# Hybrid RSA+SM4 Crypto Spring Boot Application

A Spring Boot application demonstrating hybrid encryption using RSA for key exchange and SM4 for data encryption, converted from Node.js Express.

## Features

- **RSA Key Exchange**: Secure exchange of SM4 session keys using RSA encryption
- **SM4 Encryption**: Fast symmetric encryption for message data
- **RESTful API**: Clean REST endpoints matching the original Node.js version
- **Error Handling**: Comprehensive validation and error responses
- **Documentation**: Swagger/OpenAPI integration

## API Endpoints

### Key Exchange
- `GET /publicKey` - Get server's RSA public key
- `POST /sessionKey` - Send RSA-encrypted SM4 session key

### Message Operations
- `POST /encrypt` - Encrypt message using SM4
- `POST /decrypt` - Decrypt message using SM4
- `GET /status` - Check system status

## Quick Start

1. **Run the application:**
```bash
mvn spring-boot:run
```

2. **Access Swagger UI:**
```
http://localhost:8080/swagger-ui.html
```

## Usage Flow

### 1. Get Public Key
```bash
curl -X GET "http://localhost:8080/publicKey"
```

### 2. Send Session Key (RSA-encrypted)
```bash
curl -X POST "http://localhost:8080/sessionKey" \
  -H "Content-Type: application/json" \
  -d '{"encryptedKey": "BASE64_ENCRYPTED_SESSION_KEY"}'
```

### 3. Encrypt Message
```bash
curl -X POST "http://localhost:8080/encrypt" \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello World!"}'
```

### 4. Decrypt Message
```bash
curl -X POST "http://localhost:8080/decrypt" \
  -H "Content-Type: application/json" \
  -d '{"encrypted": "ENCRYPTED_MESSAGE_HERE"}'
```

## Example Client Integration (JavaScript)

```javascript
// 1. Get server's public key
const publicKeyResponse = await fetch('/publicKey');
const { publicKey } = await publicKeyResponse.json();

// 2. Generate SM4 session key and encrypt with RSA
const sessionKey = crypto.randomBytes(16).toString('hex');
const encryptedSessionKey = crypto.publicEncrypt(publicKey, Buffer.from(sessionKey, 'hex'));

// 3. Send encrypted session key to server
await fetch('/sessionKey', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    encryptedKey: encryptedSessionKey.toString('base64')
  })
});

// 4. Now you can encrypt/decrypt messages
const encryptResponse = await fetch('/encrypt', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ message: 'Secret message' })
});
```

## Technologies Used

- Spring Boot 3.1.5
- Java 17
- BouncyCastle (for SM4 encryption)
- Maven
- Swagger/OpenAPI 3
- Lombok

## Security Features

- RSA-2048 for secure key exchange
- SM4 encryption with CBC mode and PKCS7 padding
- Secure random IV generation
- Proper key validation and error handling

## Differences from Node.js Version

1. **Thread Safety**: Session key management is thread-safe
2. **Better Error Handling**: Comprehensive validation and custom exceptions
3. **Documentation**: Built-in Swagger API documentation
4. **Type Safety**: Strong typing with DTOs and validation
5. **Enterprise Ready**: Production-ready Spring Boot structure

## Building for Production

```bash
mvn clean package
java -jar target/hybrid-rsa-sm4-crypto-1.0.0.jar
```

## License

MIT License