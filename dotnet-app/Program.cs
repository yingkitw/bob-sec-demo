// INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
using System.Diagnostics;
using System.Net.Http;
using Microsoft.AspNetCore.Mvc;
using Microsoft.Data.Sqlite;

var builder = WebApplication.CreateBuilder(args);
var app = builder.Build();

// CWE-798: hardcoded credentials / secret
const string ApiSecret = "SecretKey-Dev-987654321";

using var connection = new SqliteConnection("Data Source=:memory:");
connection.Open();
using (var createCmd = connection.CreateCommand())
{
    createCmd.CommandText = "CREATE TABLE users (name TEXT, role TEXT)";
    createCmd.ExecuteNonQuery();
}

// CWE-89: SQL injection via string interpolation
app.MapGet("/user", ([FromQuery] string name) =>
{
    using var cmd = connection.CreateCommand();
    cmd.CommandText = $"SELECT role FROM users WHERE name = '{name}'";
    using var reader = cmd.ExecuteReader();
    var results = new List<string>();
    while (reader.Read())
    {
        results.Add(reader.GetString(0));
    }
    return Results.Ok(results);
});

// CWE-78: OS command injection via Process.Start with shell
app.MapGet("/ping", ([FromQuery] string host) =>
{
    var process = new Process
    {
        StartInfo = new ProcessStartInfo
        {
            FileName = "/bin/sh",
            Arguments = $"-c \"ping -c 1 {host}\"",
            RedirectStandardOutput = true,
            UseShellExecute = false,
            CreateNoWindow = true
        }
    };
    process.Start();
    string output = process.StandardOutput.ReadToEnd();
    process.WaitForExit();
    return Results.Text(output);
});

// CWE-79: Cross-Site Scripting (XSS) via unencoded HTML response
app.MapGet("/greet", ([FromQuery] string name) =>
{
    return Results.Content($"<html><body><h1>Hello {name}</h1></body></html>", "text/html");
});

// CWE-918: Server-Side Request Forgery (SSRF)
app.MapGet("/fetch", async ([FromQuery] string url) =>
{
    var httpClientHandler = new HttpClientHandler
    {
        // CWE-295: Disabled SSL certificate validation
        ServerCertificateCustomValidationCallback = (message, cert, chain, errors) => true
    };
    using var client = new HttpClient(httpClientHandler);
    var content = await client.GetStringAsync(url);
    return Results.Text(content);
});

// CWE-601: Open Redirect
app.MapGet("/redirect", ([FromQuery] string to) =>
{
    return Results.Redirect(to);
});

app.Run();
