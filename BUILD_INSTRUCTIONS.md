# Build (recommended: GitHub Actions, free tier)
In Termux, after creating an empty GitHub repository:

    pkg install git unzip
    unzip RubiksCubeGuide-phase1.zip && cd RubiksCubeGuide
    git init -b main && git add . && git commit -m "Phase 1"
    git remote add origin https://github.com/YOUR_NAME/YOUR_REPO.git
    git push -u origin main

Use a personal access token (with repo and workflow scopes) as the password.
Then open the repository's Actions tab, pick the run, download the "apk" artifact, unzip and install.

Building on a 2 GB ARMv7 phone itself is likely to run out of memory, and needs an ARM aapt2.
Android Studio: open the folder with JDK 17 and Gradle 8.7 (no wrapper is included).
