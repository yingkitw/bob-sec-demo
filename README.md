# bob-sec-demo

> **WARNING: contains intentionally insecure code. For security-scanner demos only. Never deploy or expose to a network.**

Three small apps with classic insecure code patterns (SAST targets). Dependency pins in the manifests are patched versions, because the workspace supply-chain guard rewrites known-vulnerable pins on write.

| App | Dependencies (patched) | Code-level issues |
|-----|------------------------|-------------------|
| `node-app/` | lodash 4.18.1, minimist 1.2.6, axios 1.20.0, express 5.0.0, jsonwebtoken 9.0.0 | prototype pollution via `_.merge`, `_.template` injection, SSRF, open redirect, command injection, hardcoded JWT secret |
| `python-app/` | flask 3.1.3, jinja2 3.1.6, pyyaml 5.4, requests 2.33.0 | SQL injection, unsafe `yaml.load`, `pickle.loads`, Jinja2 SSTI, command injection, SSRF with `verify=False`, Flask debug mode, hardcoded secret |
| `java-app/` | log4j-core 2.25.4, log4j-api 2.26.1 | log injection of attacker input, SQL injection, hardcoded DB password |
| `go-app/` | jwt/v5 5.2.1, go-sqlite3 1.14.22 | SQL injection, command injection via `exec.Command`, unescaped HTML template XSS, insecure TLS `InsecureSkipVerify` SSRF, open redirect, hardcoded credentials |
| `dotnet-app/` | Microsoft.Data.Sqlite 8.0.8 | SQL injection via string interpolation, command injection via `Process.Start`, XSS via unencoded HTML, SSRF with disabled certificate validation, open redirect, hardcoded secret |

Each issue is tagged with its CWE in a comment. The original vulnerable versions that were checked against OSV.dev, and the notable CVEs they map to across various languages and ecosystems, are:

### JavaScript / TypeScript / Node.js (npm)

| Package | Vulnerable version | Notable CVEs / Advisories | Severity |
|---------|--------------------|---------------------------|----------|
| lodash | 4.17.15 | CVE-2020-8203, CVE-2021-23337, CVE-2020-28500 (Prototype Pollution / Command Injection) | High |
| minimist | 1.2.5 | CVE-2021-44906 (Prototype Pollution) | Critical (CVSS 9.8) |
| axios | 1.7.0 / 0.21.0 | CVE-2020-28168, CVE-2021-3749, CVE-2025-27152, GHSA-35jp-ww65-95wh (SSRF / Header Injection) | High (CVSS 8.7) |
| express | 4.19.2 / 4.17.1 | CVE-2024-29041, CVE-2024-43796, GHSA-qw6h-vgh9-j6wx (Open Redirect / XSS) | High / Moderate |
| next | 14.1.0 / 14.2.6 | CVE-2024-34351, CVE-2024-46982, GHSA-2464-fhr4-w9xw (Server Actions RCE / Auth Bypass) | Critical (CVSS 9.5) |
| undici | 5.28.2 / 6.19.0 | CVE-2024-30260, CVE-2024-30261, CVE-2024-24758, GHSA-2m5v-pch6-74hx (TLS Cert Bypass / Smuggling) | High (CVSS 7.5) |
| vite | 5.0.0 / 5.4.5 | CVE-2024-45812, CVE-2024-31207, CVE-2024-45811 (DOM Clobbering / `server.fs.deny` Path Traversal) | High (CVSS 7.5) |
| webpack | 5.75.0 / 5.93.0 | CVE-2023-28154, CVE-2024-43788 (Cross-realm object access RCE / DOM Clobbering XSS) | Critical (CVSS 9.8) |
| jsonwebtoken | 8.5.1 | CVE-2022-23539, CVE-2022-23540, CVE-2022-23541 (Key Confusion / Auth Bypass) | High |
| tar (node-tar) | 6.2.0 | CVE-2024-28863, GHSA-34x7-hfp2-rc4v (Path Traversal / File Overwrite) | High (CVSS 8.8) |
| path-to-regexp | 0.1.7 | CVE-2024-45296, GHSA-37ch-88jc-xwx2 (ReDoS) | High (CVSS 7.5) |

### Python (PyPI)

| Package | Vulnerable version | Notable CVEs / Advisories | Severity |
|---------|--------------------|---------------------------|----------|
| pyyaml | 5.3 | CVE-2020-1747, CVE-2020-14343 (Arbitrary Code Execution via FullLoader) | Critical (CVSS 9.8) |
| jinja2 | 2.11.2 / 3.1.3 | CVE-2020-28493, CVE-2024-34064, CVE-2024-56326 (SSTI / Sandbox Escape) | High (CVSS 8.1) |
| requests | 2.25.0 / 2.31.0 | CVE-2023-32681, CVE-2024-35195 (TLS Cert Verification Bypass / Proxy Credential Leak) | Medium / High |
| flask | 2.0.1 | CVE-2023-30861 (Cookie Session Tampering) | High (CVSS 7.5) |
| django | 5.0.6 / 4.2.14 | CVE-2024-41989, CVE-2024-41990, CVE-2024-41991, CVE-2024-42005 (SQLi / Memory Exhaustion DoS) | Critical (CVSS 9.1) |
| torch (PyTorch) | 2.5.1 / 2.1.0 | CVE-2024-5480, CVE-2025-24808, GHSA-53q9-r3pm-6pq6 (`torch.load` `weights_only=True` RCE) | Critical (CVSS 9.8) |
| transformers | 4.37.0 / 4.47.0 | CVE-2024-3568, CVE-2024-4379, GHSA-29pf-2h5f-8g72 (Model Deserialization Arbitrary Code Execution) | High / Critical (CVSS 9.6) |
| urllib3 | 2.0.7 | CVE-2023-43804, CVE-2023-45803, CVE-2024-37891 (Decompression Bomb DoS / Proxy Leak) | High (CVSS 8.9) |
| aiohttp | 3.8.5 / 3.9.3 | CVE-2024-23829, CVE-2024-23334, CVE-2024-27306 (Static Directory Traversal / HTTP Smuggling) | Critical (CVSS 9.1) |
| werkzeug | 3.0.1 / 3.0.2 | CVE-2024-34069, CVE-2024-49767 (Debugger RCE PIN calculation / `safe_join` Windows bypass) | High (CVSS 7.5) |
| fastapi | 0.109.0 | CVE-2024-24762 (ReDoS via multipart boundary parsing) | High (CVSS 7.5) |
| sqlparse | 0.4.4 | CVE-2024-4340, GHSA-2m57-hf25-phgg (Nested List Recursion DoS) | High (CVSS 8.7) |

### Java / Kotlin (Maven / Gradle)

| Package | Vulnerable version | Notable CVEs / Advisories | Severity |
|---------|--------------------|---------------------------|----------|
| log4j-core | 2.14.1 | CVE-2021-44228 (Log4Shell JNDI Lookup RCE), CVE-2021-45046, CVE-2021-45105 | Critical (CVSS 10.0) |
| spring-core / spring-webmvc | 6.1.4 / 5.3.33 | CVE-2024-22262, CVE-2024-38816, CVE-2024-38819, CVE-2024-38820 (Path Traversal / Open Redirect / SSRF) | Critical (CVSS 9.8) |
| jackson-databind | 2.15.0 / 2.17.0 | CVE-2023-35116, GHSA-j3rv-43j4-c7qm, GHSA-rmj7-2vxq-3g9f (Polymorphic Deserialization DoS/RCE) | High (CVSS 8.1) |
| struts2-core | 6.3.0 / 2.5.32 | CVE-2023-50164, CVE-2024-53677 (File Upload Parameter Pollution / Path Traversal RCE) | Critical (CVSS 9.8) |
| tomcat-embed-core | 10.1.18 / 9.0.85 | CVE-2024-21733, CVE-2024-24549, CVE-2024-50379 (HTTP Request Smuggling / TOCTOU Race Condition RCE) | Critical (CVSS 9.8) |
| h2 | 2.1.214 | CVE-2022-45868, CVE-2021-42392 (Remote Code Execution via JNDI / Weak credential handling) | Critical (CVSS 9.8) |
| commons-compress | 1.25.0 | CVE-2024-25710, CVE-2024-26308 (Infinite Loop DoS in Dump Archive / Pack200 OOM) | Medium / High (CVSS 7.5) |

### Go (Go Modules)

| Package | Vulnerable version | Notable CVEs / Advisories | Severity |
|---------|--------------------|---------------------------|----------|
| net/http & golang.org/x/net | < go1.22.2 / v0.23.0 | CVE-2023-45288, CVE-2024-24786 (HTTP/2 CONTINUATION flood DoS / URI unescape bypass) | High (CVSS 7.5) |
| github.com/gin-gonic/gin | < 1.9.1 | CVE-2020-28483, CVE-2023-29401 (Filename Path Traversal in Bind / CRLF Injection) | High (CVSS 7.5) |
| github.com/gofiber/fiber/v2 | < 2.52.5 | CVE-2024-39900, CVE-2024-36137 (CORS Misconfiguration / Memory Exhaustion DoS) | High (CVSS 7.5) |
| github.com/golang-jwt/jwt/v5 | < 5.2.1 | CVE-2024-51744 (Key Confusion / Unhandled Empty Key in HMAC verification) | High (CVSS 7.4) |
| github.com/opencontainers/runc | < 1.1.12 | CVE-2024-21626 (Leaky file descriptors container escape to host system) | Critical (CVSS 9.8) |
| github.com/hashicorp/vault | < 1.15.5 | CVE-2024-2048, CVE-2024-0761 (Vault token lease renewal DoS / OIDC Auth bypass) | High (CVSS 7.7) |

### Rust (Cargo / Crates.io)

| Package | Vulnerable version | Notable CVEs / Advisories | Severity |
|---------|--------------------|---------------------------|----------|
| rust standard library | < 1.77.2 | CVE-2024-24576 (BatBadBut - Command Injection via `Command::new` on Windows) | Critical (CVSS 10.0) |
| hyper | < 0.14.28 / 1.1.0 | CVE-2023-26964, RUSTSEC-2023-0029 (HTTP/1 Pipeling Request Smuggling / Frame Flooding) | High (CVSS 7.5) |
| tokio | < 1.38.1 / 1.35.0 | CVE-2023-22466, RUSTSEC-2023-0001 (File descriptor exhaustion / Split lock starvation) | Medium / High |
| axum | < 0.7.5 | RUSTSEC-2024-0348 (Denial of Service via multipart payload unbuffered consumption) | High (CVSS 7.5) |
| rustls | < 0.23.5 / 0.22.4 | CVE-2024-32650, RUSTSEC-2024-0336 (Unbounded memory allocation during TLS 1.3 handshakes) | High (CVSS 7.5) |
| openssl (rust-openssl) | < 0.10.60 | RUSTSEC-2023-0044 (Use-after-free in `X509StoreRef::build`) | High (CVSS 7.5) |

### C# / .NET (NuGet)

| Package | Vulnerable version | Notable CVEs / Advisories | Severity |
|---------|--------------------|---------------------------|----------|
| Microsoft.AspNetCore.App | < 8.0.7 / 7.0.20 | CVE-2024-38081, CVE-2024-35264 (HTTP/2 Server Denial of Service / Remote Code Execution) | Critical (CVSS 9.8) |
| Newtonsoft.Json | < 13.0.1 | CVE-2024-38063, CVE-2024-21907 (Stack Overflow / Quadratic parsing DoS during deep JSON nesting) | High (CVSS 7.5) |
| Microsoft.IdentityModel.Tokens | < 6.35.0 / 7.1.2 | CVE-2024-21319 (Signature validation bypass / JWT algorithm spoofing) | High (CVSS 8.2) |
| Azure.Identity | < 1.11.4 | CVE-2024-35255 (Elevation of Privilege via local token cache token manipulation) | High (CVSS 8.8) |
| System.Text.Json | < 8.0.4 / 7.0.3 | CVE-2024-30105 (Denial of Service via custom converter infinite loop) | High (CVSS 7.5) |

### PHP (Composer / Packagist)

| Package | Vulnerable version | Notable CVEs / Advisories | Severity |
|---------|--------------------|---------------------------|----------|
| laravel/framework | < 10.48.4 / 9.52.16 | CVE-2024-29895, CVE-2024-29894 (Remote Code Execution via Cookie deserialization / Query Builder SQLi) | Critical (CVSS 9.8) |
| guzzlehttp/guzzle | < 7.8.1 / 6.5.8 | CVE-2023-29197, CVE-2022-31090 (CURLOPT_HTTPAUTH environment variable leakage / SSRF on redirect) | High (CVSS 7.5) |
| symfony/http-kernel | < 6.4.4 / 5.4.36 | CVE-2024-28849 (Header injection / HTTP Cache poisoning via Request-URI) | High (CVSS 7.2) |
| phpmailer/phpmailer | < 6.9.1 | CVE-2024-31464 (Arbitrary file read / execution via Phar deserialization in attachments) | High (CVSS 7.5) |
| twig/twig | < 3.11.1 / 2.15.4 | CVE-2024-52599, CVE-2022-23614 (Template Sandbox bypass leading to code execution) | High (CVSS 8.5) |

### Ruby (RubyGems)

| Package | Vulnerable version | Notable CVEs / Advisories | Severity |
|---------|--------------------|---------------------------|----------|
| rails / actionpack | < 7.1.3.4 / 7.0.8.4 | CVE-2024-26143, CVE-2024-26142 (ReDoS in Accept header parsing / Cookie serializer RCE) | Critical (CVSS 9.8) |
| puma | < 6.4.2 / 5.6.8 | CVE-2024-21647, CVE-2023-40175 (HTTP Request Smuggling via trailer chunk parsing) | High (CVSS 7.5) |
| nokogiri | < 1.16.5 | CVE-2024-34399, CVE-2024-25062 (XML External Entity (XXE) / libxml2 Use-after-free) | High (CVSS 8.2) |
| sidekiq | < 7.1.3 | CVE-2023-26141 (Sidekiq Web UI reflected XSS / CSRF attack vector) | Moderate (CVSS 6.1) |

### C / C++

| Package / Library | Vulnerable version | Notable CVEs / Advisories | Severity |
|-------------------|--------------------|---------------------------|----------|
| xz / liblzma | 5.6.0 - 5.6.1 | CVE-2024-3094 (Malicious backdoor in upstream build script targeting OpenSSH authentication) | Critical (CVSS 10.0) |
| OpenSSL | < 3.0.13 / 3.1.5 / 3.2.1 | CVE-2024-0727, CVE-2023-5678 (Null pointer dereference in PKCS12 / Poling Poly1305 DoS) | High (CVSS 7.5) |
| cURL / libcurl | < 8.4.0 | CVE-2023-38545 (SOCKS5 heap buffer overflow RCE), CVE-2023-38546 (Cookie injection) | Critical (CVSS 9.8) |
| glibc | < 2.39 | CVE-2023-6246, CVE-2023-6779 (Heap-based buffer overflow in `__vsyslog_internal` Privilege Escalation) | Critical (CVSS 8.4) |

Run the **Attack-Surface scan** or **File-Sweep scan** workflow on this folder to see the code-level findings.
