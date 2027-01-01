#!/usr/bin/env python3
"""
Build script for the Morphe patches MPP file including:
- BroBuddy (v1.0.3)
- Murderhill (v1.1.0) 
- On Raft (v1.0.3)

Requires:
- GITHUB_TOKEN environment variable with read:packages permission for MorpheApp/registry
- Java 21+
- Gradle wrapper (included)
"""

import os
import sys
import subprocess
import shutil
import json
import zipfile

def run_cmd(cmd, cwd=None, env=None, check=True):
    """Run a command and return result."""
    print(f"Running: {cmd}")
    result = subprocess.run(cmd, shell=True, cwd=cwd, env=env, capture_output=True, text=True)
    if result.stdout:
        print(result.stdout)
    if result.stderr:
        print(result.stderr, file=sys.stderr)
    if check and result.returncode != 0:
        raise RuntimeError(f"Command failed: {cmd}")
    return result

def main():
    repo_root = os.path.dirname(os.path.abspath(__file__))
    os.chdir(repo_root)
    
    # Check for GitHub token
    github_token = os.environ.get('GITHUB_TOKEN') or os.environ.get('GH_TOKEN')
    if not github_token:
        print("ERROR: GITHUB_TOKEN environment variable not set.")
        print("Please set GITHUB_TOKEN with read:packages permission for MorpheApp/registry")
        print("You can create one at: https://github.com/settings/tokens")
        sys.exit(1)
    
    # Set up environment for Gradle
    build_env = os.environ.copy()
    build_env['GITHUB_TOKEN'] = github_token
    build_env['GITHUB_ACTOR'] = 'alaeddinefaouzi'  # or your GitHub username
    
    print("=== Building Morphe Patches MPP ===")
    print(f"Repo: {repo_root}")
    print(f"GitHub Actor: {build_env['GITHUB_ACTOR']}")
    
    # Step 1: Build patches with Gradle
    print("\n--- Step 1: Building patches with Gradle ---")
    run_cmd('./gradlew :patches:buildAndroid --no-daemon', env=build_env)
    
    # Step 2: Generate patches list
    print("\n--- Step 2: Generating patches list ---")
    run_cmd('./gradlew generatePatchesList --no-daemon', env=build_env)
    
    # Step 3: Verify outputs
    print("\n--- Step 3: Verifying outputs ---")
    patches_dir = os.path.join(repo_root, 'patches', 'build', 'libs')
    mpp_files = [f for f in os.listdir(patches_dir) if f.endswith('.mpp')]
    if not mpp_files:
        raise RuntimeError("No .mpp file generated!")
    
    mpp_file = mpp_files[0]
    mpp_path = os.path.join(patches_dir, mpp_file)
    print(f"Generated MPP: {mpp_path}")
    print(f"Size: {os.path.getsize(mpp_path)} bytes")
    
    # Step 4: Copy to release directory
    print("\n--- Step 4: Copying to release directory ---")
    release_dir = os.path.join(repo_root, 'release')
    os.makedirs(release_dir, exist_ok=True)
    release_mpp = os.path.join(release_dir, mpp_file)
    shutil.copy2(mpp_path, release_mpp)
    print(f"Copied to: {release_mpp}")
    
    # Step 5: Copy patches-list.json
    patches_list_src = os.path.join(repo_root, 'patches-list.json')
    patches_list_dst = os.path.join(release_dir, 'patches-list.json')
    if os.path.exists(patches_list_src):
        shutil.copy2(patches_list_src, patches_list_dst)
        print(f"Copied patches-list.json to: {patches_list_dst}")
    
    # Step 6: Create bundle manifest
    print("\n--- Step 6: Creating bundle manifest ---")
    bundle_manifest = {
        "version": "1.0.12",
        "created_at": subprocess.run(['date', '-u', '+%Y-%m-%dT%H:%M:%SZ'], capture_output=True, text=True).stdout.strip(),
        "description": "Morphe Game Patches - BroBuddy v1.0.3, Murderhill v1.1.0, On Raft v1.0.3",
        "download_url": f"https://github.com/alaeddinefaouzi/morphe-patches/releases/download/v1.0.12/{mpp_file}"
    }
    bundle_path = os.path.join(release_dir, 'patches-bundle.json')
    with open(bundle_path, 'w') as f:
        json.dump(bundle_manifest, f, indent=2)
    print(f"Created: {bundle_path}")
    
    print("\n=== Build Complete ===")
    print(f"MPP file: {release_mpp}")
    print(f"Patches list: {patches_list_dst}")
    print(f"Bundle manifest: {bundle_path}")
    print("\nTo release: git tag v1.0.12 && git push origin v1.0.12")

if __name__ == '__main__':
    main()
