"""Exercise both Lab 01 APIs with Python 3's standard library. Use a lab database."""
import argparse
import json
from secrets import randbelow
from urllib.error import HTTPError
from urllib.request import Request, urlopen


def call(method, path, body=None, expected=200):
    payload = json.dumps(body).encode() if body is not None else None
    request = Request(base + path, data=payload, method=method,
                      headers={"Content-Type": "application/json"})
    try:
        response = urlopen(request, timeout=15)
    except HTTPError as error:
        response = error
    with response:
        data = response.read().decode()
        print(response.status, method, path)
        if response.status != expected:
            raise AssertionError(f"Expected HTTP {expected}, received {response.status}: {data}")
        return json.loads(data) if expected < 400 else None


def matching(path, record_id):
    results = call("GET", path)
    return [item for item in results if item["id"] == record_id]


def check_saved(owner_id, member_id, project_id):
    owner = call("GET", f"/developers/{owner_id}")
    project = call("GET", f"/projects/{project_id}")
    assert owner["bio"] == "Updated bio" and owner["skills"] == ["Java"]
    assert project["status"] == "IN_PROGRESS" and project["title"] == "Lab team"
    assert project["ownerId"] == owner_id and project["memberIds"] == [member_id]
    assert matching(f"/developers/{owner_id}/projects", project_id) == [project]
    assert matching(f"/projects/developer/{member_id}", project_id) == [project]
    assert matching("/projects/search?skill=pOsTgReSql", project_id) == [project]


def exercise(java_id, postgres_id):
    # Unique contact fields permit repeated runs in the same lab database.
    suffix = str(10000000 + randbelow(90000000))
    profile = dict(name="Lab Owner", email=f"owner{suffix}@example.org", phoneNumber="91" + suffix,
                   bio="Initial bio", yearsOfExperience=1.5, city="Pune",
                   gitHubUrl=f"https://github.com/lab-{suffix}",
                   skillIds=[java_id, postgres_id, java_id])
    owner = call("POST", "/developers", profile, 201)
    owner_id = owner["id"]
    owner_path = f"/developers/{owner_id}"
    assert set(owner) == set(profile) | {"id", "linkedInUrl", "skills", "createdAt", "updatedAt"}
    assert owner["skills"] == ["Java", "PostgreSQL"] and owner["skillIds"] == [java_id, postgres_id]
    initial = call("GET", owner_path)
    assert initial == owner
    assert matching("/developers", owner_id) == [initial]
    assert matching("/developers/search?skill=jAvA", owner_id) == [initial]
    call("POST", "/developers", profile, 409)
    member = call("POST", "/developers", dict(name="Lab Member", email=f"member{suffix}@example.org",
                  phoneNumber="92" + suffix, bio="Databases", yearsOfExperience=2,
                  skillIds=[postgres_id]), 201)
    member_id = member["id"]
    call("PATCH", owner_path, {"phoneNumber": member["phoneNumber"]}, 409)
    call("PUT", owner_path, {"name": "Incomplete"}, 400)
    replacement = {key: profile[key] for key in ("name", "email", "phoneNumber", "bio", "yearsOfExperience")}
    replaced = call("PUT", owner_path, replacement)
    assert replaced["city"] is None and replaced["gitHubUrl"] is None and replaced["skills"] == []
    patched = call("PATCH", owner_path, {"bio": "Updated bio", "name": None, "skillIds": [java_id]})
    assert patched["name"] == profile["name"] and patched["email"] == profile["email"]
    assert patched["createdAt"] == initial["createdAt"] and patched["id"] == owner_id
    assert call("GET", owner_path + "/projects") == []

    request = dict(title="Lab team", description="Build the API", status="OPEN", ownerId=owner_id)
    project = call("POST", "/projects", request, 201)
    project_id = project["id"]
    path = f"/projects/{project_id}"
    assert set(project) == set(request) | {"id", "memberIds", "createdAt", "updatedAt"}
    original = call("GET", path)
    assert original == project
    assert matching("/projects", project_id) == [original]
    assert matching("/projects/search?skill=java", project_id) == [original]
    assert not matching("/projects/search?skill=PostgreSQL", project_id)
    call("PUT", path, {"title": "Missing fields"}, 400)
    full = dict(request, description="Test the API", memberIds=[member_id, member_id])
    updated = call("PUT", path, full)
    assert updated["id"] == project_id and updated["createdAt"] == original["createdAt"]
    assert updated["memberIds"] == [member_id]
    changed = call("PATCH", path, {"status": "IN_PROGRESS", "title": None})
    assert changed["title"] == request["title"] and changed["description"] == full["description"]
    assert changed["memberIds"] == [member_id]
    call("PATCH", path, {"memberIds": []})
    assert not matching(f"/developers/{member_id}/projects", project_id)
    call("PATCH", path, {"memberIds": [member_id]})

    # When two people on the same project share a skill it must still appear once.
    member_path = f"/developers/{member_id}"
    skilled = call("PATCH", member_path, {"skillIds": [java_id, postgres_id]})
    assert skilled["updatedAt"] != member["updatedAt"]
    assert len(matching("/projects/search?skill=Java", project_id)) == 1
    call("PATCH", member_path, {"skillIds": [postgres_id]})

    missing = 9223372036854775807
    for module in ("developers", "projects"):
        assert call("GET", f"/{module}/search?skill=missing-{suffix}") == []
        call("GET", f"/{module}/{missing}", expected=404)
        call("GET", f"/{module}/search?skill=", expected=400)
    call("GET", f"/developers/{missing}/projects", expected=404)
    call("PATCH", owner_path, {"skillIds": [missing]}, 404)
    call("PATCH", path, {"ownerId": missing}, 404)
    call("PATCH", path, {"memberIds": [missing]}, 404)
    check_saved(owner_id, member_id, project_id)
    print(f"After restarting the app, rerun with --recheck {owner_id} {member_id} {project_id}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base", default="http://localhost:8080/api/v1")
    parser.add_argument("--java-id", type=int, default=1)
    parser.add_argument("--postgres-id", type=int, default=2)
    parser.add_argument("--recheck", nargs=3, type=int, metavar=("OWNER", "MEMBER", "PROJECT"))
    options = parser.parse_args()
    base = options.base.rstrip("/")
    if options.recheck:
        check_saved(*options.recheck)
    else:
        exercise(options.java_id, options.postgres_id)
    print("All checks passed.")
