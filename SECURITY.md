# Security policy

## Reporting a vulnerability

Please don't report security problems in a public issue. Use GitHub's private reporting
instead: on the repository's **Security** tab, choose **Report a vulnerability**
([direct link](https://github.com/mjmetter/brxm-spa-visual-editing/security/advisories/new)).
Only the maintainer sees the report. If you can't use GitHub, email
[opensource@michaelmetternich.com](mailto:opensource@michaelmetternich.com) instead.

Include what you found, how to reproduce it (brXM version, request, Page Model API
response), and what an attacker could do with it.

## What to expect

This project is maintained by one person in their own time. You can expect a first reply
within two weeks, and a fix or a decision as soon after as the problem warrants. You'll be
credited in the advisory unless you'd rather not be.

## Supported versions

Only the latest release and `main` get security fixes.

## Scope

The decorator sits in the request path of the Page Model API, so things that are in scope
include:

- preview or editing metadata (channel-manager comments, unpublished content, document
  handle ids) appearing in the **live** Page Model API response, not only in Experience
  manager preview requests
- content values reaching the SPA unescaped through the metadata the decorator adds, for
  example script injection in the Experience manager
- anything in the decorator that lets a request switch itself into preview or edit mode

Out of scope:

- vulnerabilities in Bloomreach Experience Manager itself, including how it decides that a
  request is a channel-manager preview request: report those to Bloomreach
- SPA frontends that render the metadata unsafely
