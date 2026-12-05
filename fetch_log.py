#!/usr/bin/env python3
"""Fetch a GitHub Actions job log for repo mrai-tech/proj-ghost.
Usage: fetch_log.py <job_id> <out_path>
"""
import io, sys, urllib.request
sys.path.insert(0, "/home/hatch/workspace/custom-connectors/custom.github/bin")
from gh_api import API, CRED, HOSTS
from dynamic_credentials import add_surrogate_to_request

class CaptureRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        raise RedirectFound(newurl)

class RedirectFound(Exception):
    def __init__(self, url):
        super().__init__(url)
        self.url = url

job_id, out = sys.argv[1], sys.argv[2]
url = f"{API}/repos/mrai-tech/proj-ghost/actions/jobs/{job_id}/logs"
req = urllib.request.Request(url, method="GET")
req.add_header("Accept", "application/vnd.github+json")
add_surrogate_to_request(req, CRED, allowed_hosts=HOSTS)
opener = urllib.request.build_opener(CaptureRedirect())
try:
    with opener.open(req, timeout=60) as resp:
        data = resp.read()
except RedirectFound as exc:
    print("redirect to:", exc.url[:80])
    with urllib.request.urlopen(exc.url, timeout=120) as resp:
        data = resp.read()
with open(out, "wb") as fh:
    fh.write(data)
print("wrote", out, len(data))
