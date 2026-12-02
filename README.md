# bob-sec-demo

> **WARNING: contains intentionally insecure code. For security-scanner demos only. Never deploy or expose to a network.**

Three small apps with classic insecure code patterns (SAST targets). Dependency pins in the manifests are patched versions, because the workspace supply-chain guard rewrites known-vulnerable pins on write.

| App | Dependencies (patched) | Code-level issues |
|-----|------------------------|-------------------|
| `node-app/` | lodash 4.18.1, minimist 1.2.6, axios 1.20.0, express 5.0.0, jsonwebtoken 9.0.0 | prototype pollution via `_.merge`, `_.template` injection, SSRF, open redirect, command injection, hardcoded JWT secret |
| `python-app/` | flask 3.1.3, jinja2 3.1.6, pyyaml 5.4, requests 2.33.0 | SQL injection, unsafe `yaml.load`, `pickle.loads`, Jinja2 SSTI, command injection, SSRF with `verify=False`, Flask debug mode, hardcoded secret |
| `java-app/` | log4j-core 2.25.4, log4j-api 2.26.1 | log injection of attacker input, SQL injection, hardcoded DB password |

Each issue is tagged with its CWE in a comment. The original vulnerable versions that were checked against OSV.dev, and the CVEs they map to, are:

| Package | Vulnerable version | Notable CVEs |
|---------|--------------------|--------------|
| lodash | 4.17.15 | CVE-2020-8203, CVE-2021-23337, CVE-2020-28500 |
| minimist | 1.2.5 | CVE-2021-44906 (CVSS 9.8) |
| axios | 0.21.0 | CVE-2020-28168, CVE-2021-3749, CVE-2025-27152 |
| express | 4.17.1 | CVE-2024-29041, CVE-2024-43796 |
| jsonwebtoken | 8.5.1 | CVE-2022-23539, CVE-2022-23540, CVE-2022-23541 |
| pyyaml | 5.3 | CVE-2020-1747, CVE-2020-14343 (CVSS 9.8) |
| jinja2 | 2.11.2 | CVE-2020-28493, CVE-2024-34064, CVE-2024-56326 |
| requests | 2.25.0 | CVE-2023-32681, CVE-2024-35195, CVE-2024-47081 |
| flask | 2.0.1 | CVE-2023-30861 |
| log4j-core | 2.14.1 | CVE-2021-44228 (Log4Shell, CVSS 10), CVE-2021-45046, CVE-2021-45105 |

Run the **Attack-Surface scan** or **File-Sweep scan** workflow on this folder to see the code-level findings.
