# bob-sec-demo

> **WARNING: contains intentionally insecure code. For security-scanner demos only. Never deploy or expose to a network.**

Small apps with classic insecure code patterns (SAST targets) and dependency pins that fall inside the 2026 CVE ranges listed below (SCA targets). Each pin falls inside the affected range of at least one 2026 CVE, and the code calls the affected API so the finding is reachable.

| App | Vulnerable dependencies (2026 CVEs) | Code-level issues |
|-----|-------------------------------------|-------------------|
| `node-app/` | lodash 4.17.23 (CVE-2026-4800 `_.template` imports, CVE-2026-2950 `_.omit`), axios 1.17.0 (CVE-2026-101907 fetch adapter `maxRedirects`, CVE-2026-101903 / CVE-2026-101906 ReDoS), tar 7.5.17 (CVE-2026-59873 decompression DoS), minimist 1.2.6, express 5.0.0, jsonwebtoken 9.0.0 | prototype pollution via `_.merge`, `_.template` injection (query and `imports` key names), `_.omit` with user-supplied path, SSRF via fetch adapter, tar extraction of user-supplied archive, open redirect, command injection, hardcoded JWT secret |
| `python-app/` | flask 3.1.2 (CVE-2026-27205), werkzeug 3.1.5 (CVE-2026-27199 `safe_join`), requests 2.32.5 (CVE-2026-25645 `extract_zipped_paths`), urllib3 2.6.0 (CVE-2026-97689, CVE-2026-44432), sqlparse 0.5.5 (CVE-2026-54284, CVE-2026-71491), jinja2 3.1.6, pyyaml 5.4 | SQL injection, unsafe `yaml.load`, `pickle.loads`, Jinja2 SSTI, command injection, SSRF with `verify=False`, `safe_join` on user path, streamed urllib3 response, sqlparse on untrusted SQL, Flask debug mode, hardcoded secret |
| `java-app/` | log4j-core 2.25.3 (CVE-2026-34478, CVE-2026-34477), log4j-api 2.25.3 (CVE-2026-49844), jackson-databind 2.18.7 (CVE-2026-54513 `allowIfSubTypeIsArray` bypass, CVE-2026-91776, CVE-2026-91777) | log injection of attacker input, SQL injection, hardcoded DB password, polymorphic deserialization of untrusted JSON |
| `go-app/` | golang.org/x/net 0.54.0 (CVE-2026-25680 `html.Parse` DoS), jwt/v5 5.2.1, go-sqlite3 1.14.22 | SQL injection, command injection via `exec.Command`, unescaped HTML template XSS, insecure TLS `InsecureSkipVerify` SSRF, open redirect, hardcoded credentials, HTML parse of untrusted request body |
| `dotnet-app/` | Microsoft.Data.Sqlite 8.0.8 (no 2026 CVE found; System.Text.Json CVE-2026-120796 only affects .NET 11 previews, this app targets net8.0) | SQL injection via string interpolation, command injection via `Process.Start`, XSS via unencoded HTML, SSRF with disabled certificate validation, open redirect, hardcoded secret |

Each issue is described in the table above; no source comments flag them. The tables below list vulnerabilities **published in 2026** on [cve.org](https://www.cve.org/) for popular packages across ecosystems. Each CVE was confirmed as `PUBLISHED` via the CVE Services API (`https://cveawg.mitre.org/api/cve/<id>`), and severity is the CVSS base score from the CVE record. Candidate CVEs were found through GitHub Advisory Database package filters; the top entries per package (by CVSS) are shown.

### JavaScript / TypeScript / Node.js (npm)

| Package | Affected versions | 2026 CVEs | Severity |
|---------|-------------------|-----------|----------|
| next | `>= 13.4.0, < 15.5.24` / `>= 16.0.0, < 16.3.3` / `>= 13.4.13, < 15.5.16` | CVE-2026-75604: Next.js: Unauthenticated Remote Code Execution on windows-hosted servers<br>CVE-2026-44578: Next.js: Server-side request forgery in applications using WebSocket upgrades<br>CVE-2026-94483: Next.js: Server-Side Request Forgery in Image Optimization<br>CVE-2026-64649: Next.js: Server-Side Request Forgery in Server Actions on Custom Servers | Critical (CVSS 9) |
| axios | `>= 1.0.0, < 1.16.0` / `<= 0.31.1` / `>= 1.15.0, < 1.16.0` | CVE-2026-44494: Axios: Full Man-in-the-Middle via Prototype Pollution Gadget in `config.proxy`<br>CVE-2026-44492: Axios: shouldBypassProxy does not recognize IPv4-mapped IPv6 addresses, allowing NO_PROXY bypas<br>CVE-2026-101909: Axios: Prototype Pollution Gadget in axios toFormData Options<br>CVE-2026-67320: axios before 0.33.0 Prototype Pollution via Node HTTP adapter | High (CVSS 8.7) |
| undici | `>= 4.2.1, < 6.29.1` / `>= 7.0.0, < 7.30.1` / `>= 8.11.0, < 8.11.2` | CVE-2026-87018: undici vulnerable to Denial of Service via TLS 1.2 certificate-changing renegotiation<br>CVE-2026-109855: undici WebSocket client vulnerable to Denial of Service via failed HTTP/2 handshake<br>CVE-2026-109869: undici vulnerable to Denial of Service via unhandled error on excessive content-encodings<br>CVE-2026-19534: undici vulnerable to Denial of Service via unrequested WebSocket subprotocol | High (CVSS 7.5) |
| vite | `>= 8.0.0, <= 8.0.15` / `>= 7.0.0, <= 7.3.4` / `>= 8.0.0, <= 8.0.4` | CVE-2026-53571: Vite: `server.fs.deny` bypass on Windows alternate paths<br>CVE-2026-39364: Vite has a `server.fs.deny` bypass with queries<br>CVE-2026-39363: Vite Affected by Arbitrary File Read via Vite Dev Server WebSocket<br>CVE-2026-112942: launch-editor: `fs.existsSync()` existence check can be bypassed on Windows | High (CVSS 8.2) |
| lodash | `>= 4.0.0, <= 4.17.23` / `= 4.17.23` | CVE-2026-4800: lodash vulnerable to Code Injection via `_.template` imports key names<br>CVE-2026-2950: lodash vulnerable to Prototype Pollution via array path bypass in `_.unset` and `_.omit` | High (CVSS 8.1) |
| tar (node-tar) | `<= 7.5.18` / `<= 7.5.3` / `<= 7.5.17` | CVE-2026-59873: node-tar: Decompression/parse DoS via unlimited input<br>CVE-2026-23950: node-tar has Race Condition in Path Reservations via Unicode Ligature Collisions on macOS APFS<br>CVE-2026-59874: node-tar: Negative tar entry size causes infinite loop in archive replace<br>CVE-2026-31802: node-tar Symlink Path Traversal via Drive-Relative Linkpath | Critical (CVSS 9.2) |
| path-to-regexp | `>= 8.0.0, < 8.4.0` / `< 0.1.13` | CVE-2026-4926: path-to-regexp vulnerable to Denial of Service via sequential optional groups<br>CVE-2026-4867: path-to-regexp vulnerable to Regular Expression Denial of Service via multiple route parameters<br>CVE-2026-4923: path-to-regexp vulnerable to Regular Expression Denial of Service via multiple wildcards | High (CVSS 7.5) |

### Python (PyPI)

| Package | Affected versions | 2026 CVEs | Severity |
|---------|-------------------|-----------|----------|
| torch (PyTorch) | `< 2.10.0` | CVE-2026-24747: PyTorch Vulnerable to Remote Code Execution via Untrusted Checkpoint Files | High (CVSS 8.8) |
| transformers (HuggingFace) | `< 5.5.0` / `>= 4.49.0, <= 5.8.1` / `< 5.3.0` | CVE-2026-5241: Policy Bypass in LightGlue Nested Config Resolution in huggingface/transformers<br>CVE-2026-80047: Hugging Face Transformers library writes remote code to disk prior to consent check<br>CVE-2026-4372: Arbitrary Remote Code Execution via `_attn_implementation_internal` Config Injection in hugging<br>CVE-2026-9856: Path Traversal in huggingface/transformers | High (CVSS 8) |
| django | `< 4.2.30` / `< 5.2.13` / `< 5.2.17` / `< 6.0.4` / `< 6.0.8` | CVE-2026-4277: Privilege abuse in GenericInlineModelAdmin<br>CVE-2026-15307: Server-side file-write and request forgery via spatial lookups<br>CVE-2026-3902: ASGI header spoofing via underscore/hyphen conflation<br>CVE-2026-33034: Potential denial-of-service vulnerability in ASGI requests via memory upload limit bypass | Critical (CVSS 9.8) |
| aiohttp | `<= 3.14.3` | CVE-2026-128126: AIOHTTP: Too many URL-encoded form fields block the event loop<br>CVE-2026-128127: AIOHTTP: Base64 multipart parts bypass client_max_size<br>CVE-2026-128131: AIOHTTP: Concatenated compressed streams cause excessive CPU use<br>CVE-2026-128132: AIOHTTP: WebSocket receive queue limits bypassed by small or compressed messages | High (CVSS 8.7) |
| werkzeug | `< 3.1.6` | CVE-2026-102598: Werkzeug safe_join() allows Windows special device names<br>CVE-2026-27199: Werkzeug safe_join() allows Windows special device names<br>CVE-2026-21860: Werkzeug safe_join() allows Windows special device names with compound extensions | Medium (CVSS 6.3) |
| requests | `< 2.33.0` | CVE-2026-25645: Requests has Insecure Temp File Reuse in its extract_zipped_paths() utility function | Medium (CVSS 4.4) |
| urllib3 | `>= 1.10.3, < 2.8.0` / `>= 2.6.0, < 2.7.0` / `>= 1.22, < 2.6.3` | CVE-2026-97689: urllib3: HTTPResponse.stream()/read_chunked() buffers an unbounded chunk-size line into memory<br>CVE-2026-44432: urllib3: Decompression-bomb safeguards bypassed in parts of the streaming API<br>CVE-2026-21441: urllib3 vulnerable to decompression-bomb safeguard bypass when following HTTP redirects (stream<br>CVE-2026-44431: urllib3: Sensitive headers forwarded across origins in proxied low-level redirects | High (CVSS 8.9) |
| sqlparse | `<= 0.5.5` / `<= 0.5.6.dev0` | CVE-2026-54284: sqlparse: TokenList.__init__ materializes O(subtree) value per group, causing CPU DoS before de<br>CVE-2026-71491: sqlparse: Quadratic O(n²) DoS in group_comments<br>CVE-2026-59893: sqlparse: Inefficient Regex Handling of Dollar-Quoted SQL Literals Leads to ReDoS (Denial of Se<br>CVE-2026-59894: sqlparse: Generated Python and PHP snippets allow SQL string breakout through unescaped backsla | High (CVSS 8.7) |
| flask | `< 3.1.3` | CVE-2026-27205: Flask session does not add `Vary: Cookie` header when accessed in some ways | Low (CVSS 2.3) |

### Java / Kotlin (Maven / Gradle)

| Package | Affected versions | 2026 CVEs | Severity |
|---------|-------------------|-----------|----------|
| spring-core | `>= 7.0.0, <= 7.0.7` / `>= 6.2.0, <= 6.2.18` | CVE-2026-41848: Spring Framework Denial of Service via AntPathMatcher | Low (CVSS 3.7) |
| tomcat-embed-core | `>= 11.0.20, < 11.0.25` / `>= 10.1.53, <= 10.1.57` / `>= 11.0.0-M1, < 11.0.25` | CVE-2026-65637: Apache Tomcat: HTTP/2 no-authority bypass of strict SNI validation - CVE-2026-32990 fix incompl<br>CVE-2026-65905: Apache Tomcat: Limited replay attack possible with DIGEST authentication<br>CVE-2026-43512: Apache Tomcat: Digest authenticator will authenticate any unknown user<br>CVE-2026-41293: Apache Tomcat: HTTP/2 request headers not validated | Critical (CVSS 9.8) |
| jackson-databind | `>= 2.10.0, < 2.18.8` / `>= 2.19.0, < 2.21.4` / `>= 2.10.0, <= 2.18.7` | CVE-2026-54513: jackson-databind: Array subtype allowlist bypass in BasicPolymorphicTypeValidator (allowIfSubTy<br>CVE-2026-54512: jackson-databind: PolymorphicTypeValidator bypass via generic type parameters allows arbitrary <br>CVE-2026-91777: jackson-databind: quadratic forward-reference completion in Collection and Map deserializers<br>CVE-2026-91776: jackson-databind: unbounded growth of the type id cache in TypeDeserializerBase retains every u | High (CVSS 8.1) |
| log4j-core | `>= 2.7, < 2.25.4` / `>= 3.0.0-beta1, <= 3.0.0-beta2` / `>= 2.21.0, < 2.25.4` | CVE-2026-34479: Apache Log4j 1 to Log4j 2 bridge: Silent log event loss in Log4j1XmlLayout due to unescaped XML<br>CVE-2026-34478: Apache Log4j Core: Log injection in Rfc5424Layout due to silent configuration incompatibility<br>CVE-2026-34480: Apache Log4j Core: Silent log event loss in XmlLayout due to unescaped XML 1.0 forbidden charac<br>CVE-2026-34477: Apache Log4j Core: verifyHostName attribute silently ignored in TLS configuration, allowing hos | Medium (CVSS 6.9) |

### Go (Go Modules)

| Package | Affected versions | 2026 CVEs | Severity |
|---------|-------------------|-----------|----------|
| golang.org/x/net | `< 0.55.0` | CVE-2026-25680: Invoking denial of service when parsing arbitrary HTML in golang.org/x/net/html | Medium (CVSS 6.5) |
| github.com/opencontainers/runc | `<= 1.3.5` / `>= 1.4.0, <= 1.4.2` | CVE-2026-41579: runc: Malicious image with /dev symlink can trigger limited host filesystem integrity violation | Low (CVSS 3.3) |
| github.com/gofiber/fiber/v2 | `>= 2.52.1, <= 2.52.2` / `< 2.52.12` / `<= 2.52.13` | CVE-2026-119285: Fiber: CORS wildcard origins matched without a dot boundary, allowing credentialed cross-origin<br>CVE-2026-25882: Fiber has a Denial of Service Vulnerability via Route Parameter Overflow<br>CVE-2026-45045: Fiber: X-Real-IP Spoofing via Header.Add() in BalancerForward<br>CVE-2026-42554: Fiber: XSS in AutoFormat Content Negotiation | Medium (CVSS 5.9) |
| github.com/hashicorp/vault | `>= 0.10.0, <= 1.21.4` / `<= 1.21.4` / `>= 0.11.2, <= 1.21.4` | CVE-2026-3605: Vault KVv2 Metadata and Secret Deletion Policy Bypass Denial-of-Service<br>CVE-2026-5807: Vault Vulnerable to Denial-of-Service via Unauthenticated Root Token Generation/Rekey Operation<br>CVE-2026-4525: Vault Token Leaked to Backends via Authorization: Bearer Passthrough Header<br>CVE-2026-5052: Vault Vulnerable to Server-Side Request Forgery in ACME Challenge Validation via Attacker-Contr | High (CVSS 8.1) |

### Rust (Cargo / Crates.io)

| Package | Affected versions | 2026 CVEs | Severity |
|---------|-------------------|-----------|----------|
| tokio | `= 1.54.0` | CVE-2026-115567: Tokio: Race condition in `tokio::time::Interval` | Medium (CVSS 5.8) |
| openssl (rust-openssl) | `>= 0.9.7, < 0.10.79` / `>= 0.9.24, < 0.10.78` / `>= 0.10.39, < 0.10.78` | CVE-2026-42327: rust-openssl: undefined behavior in X509Ref::ocsp_responders for certificates with non-UTF-8 OC<br>CVE-2026-41898: rust-openssl: Unchecked callback-returned length in PSK and cookie generate trampolines can cau<br>CVE-2026-41681: rust-openssl: MdCtxRef::digest_final() writes past caller buffer with no length check<br>CVE-2026-41676: rust-openssl: Deriver::derive and PkeyCtxRef::derive can overflow short buffers on OpenSSL 1.1. | High (CVSS 8.7) |

### C# / .NET (NuGet)

| Package | Affected versions | 2026 CVEs | Severity |
|---------|-------------------|-----------|----------|
| System.Text.Json | `>= 11.0.0-preview.1.26104.118, <= 11.0.0-rc.3.26522.148` | CVE-2026-120796: .NET Denial of Service Vulnerability | Medium (CVSS 5.3) |

### PHP (Composer / Packagist)

| Package | Affected versions | 2026 CVEs | Severity |
|---------|-------------------|-----------|----------|
| laravel/framework | `>= 13.0.0, < 13.27.0` / `>= 12.0.0, < 12.68.0` / `>= 12.45.0, < 12.68.0` | CVE-2026-114509: Laravel TokenGuard authentication bypass through non-string API credentials<br>CVE-2026-114508: Laravel relationship inclusion can trigger unauthorized data destruction<br>CVE-2026-102279: Laravel: XSS in Debug Page Information<br>CVE-2026-128083: Laravel: Task Output Injection - Concurrency Process | Critical (CVSS 9.2) |
| twig/twig | `>= 2.16.0, <= 2.16.1` / `>= 3.9.0, < 3.26.0` / `>= 3.15.0, < 3.26.0` | CVE-2026-24425: Twig 2.16.x & 3.9.0-3.25.x Sandbox Bypass via SourcePolicyInterface<br>CVE-2026-46640: Twig: Arbitrary PHP code execution via `_self.(<string>)` macro-reference compilation<br>CVE-2026-46633: Twig: PHP code injection via `{% use %}` template name<br>CVE-2026-46634: Twig: `template_from_string()` escapes a SourcePolicy-driven sandbox via synthesized template n | High (CVSS 8.7) |
| symfony/http-kernel | `>= 7.4.0, < 7.4.12` / `>= 8.0.0, < 8.0.12` / `< 5.4.56` | CVE-2026-45075: Symfony: HEAD Request Bypasses methods: ['GET'] Filter in #[IsGranted] / #[IsSignatureValid] / <br>CVE-2026-123339: Symfony: Inline Fragments Let Untrusted Forwarded Headers Set the Host, Scheme and Port of the  | High (CVSS 8.3) |
| guzzlehttp/guzzle | `< 7.15.1` / `< 7.15.2` / `>= 8.0.0, < 8.0.1` | CVE-2026-67354: guzzlehttp/guzzle before 7.15.1 URI Fragment Disclosure via Referer<br>CVE-2026-67355: guzzlehttp/guzzle before 7.15.1 Host-only Cookie Scope<br>CVE-2026-69246: Guzzle: Noncanonical host can bypass host-based checks<br>CVE-2026-67353: guzzlehttp/guzzle before 7.15.1 Unbounded Cookie Denial of Service | High (CVSS 8.2) |

### Ruby (RubyGems)

| Package | Affected versions | 2026 CVEs | Severity |
|---------|-------------------|-----------|----------|
| actionpack | `>= 8.1.0.beta1, < 8.1.4.1` / `< 8.0.5.2` | CVE-2026-126081: Action Pack: Possible Strong Parameters bypass in Parameters#each_key<br>CVE-2026-126083: Action Pack: Possible IP spoofing in Action Dispatch RemoteIp<br>CVE-2026-126077: Action Pack: Possible sensitive session information leak in Active Storage proxy mode<br>CVE-2026-126072: Action Pack: Possible DoS vulnerability in Action Controller Live streaming | High (CVSS 7.5) |
| nokogiri | `< 1.19.3` / `>= 1.5.1, < 1.19.1` / `< 1.19.5` | CVE-2026-79770: Nokogiri before 1.19.3 ReDoS via CSS selector tokenizer<br>CVE-2026-79771: Nokogiri before 1.19.3 Memory Leak via XSLT Transform<br>CVE-2026-79772: Nokogiri before 1.19.1 Unchecked Return Value canonicalize<br>CVE-2026-126062: Nokogiri : Possible SSRF on JRuby when resolving external DTDs or entities with `NONET` set | High (CVSS 8.7) |
| puma | `>= 8.0.0, < 8.0.2` / `>= 5.5.0, < 7.2.1` | CVE-2026-47737: Puma PROXY Protocol v1 Accepts Repeated Protocol Headers on Persistent Connections<br>CVE-2026-47736: Puma PROXY Protocol v1 Parser Allows Remote Memory Exhaustion | High (CVSS 7.5) |

Run the **Attack-Surface scan** or **File-Sweep scan** workflow on this folder to see the code-level findings.
