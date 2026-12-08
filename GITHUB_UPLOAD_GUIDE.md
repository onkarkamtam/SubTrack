# GitHub Upload Guide for SubTrack

## Prerequisites

Before uploading, ensure:
- ✅ All changes have been tested locally
- ✅ Application runs successfully with environment variables
- ✅ No hardcoded passwords in any files
- ✅ You have a GitHub account

## Step 1: Create GitHub Repository

1. Go to [GitHub](https://github.com)
2. Log in to your account
3. Click the **"+"** icon (top right) → **"New repository"**
4. Configure repository:
   - **Repository name**: `SubTrack` (or your preferred name)
   - **Description**: "Smart subscription management system built with Spring Boot, Spring Security, and MySQL"
   - **Visibility**: Choose **Public** or **Private**
     - Public: Anyone can see it (good for portfolio)
     - Private: Only you and invited collaborators can see it
   - **Important**: Do NOT check "Initialize this repository with a README"
   - Leave all other checkboxes unchecked
5. Click **"Create repository"**

## Step 2: Prepare Local Repository

Open IntelliJ IDEA Terminal (bottom of window) or Windows Command Prompt, navigate to your project directory:

```cmd
cd "c:\Users\lenovo\Downloads\SubTrack_Fixed\SubTrack_Final_Project"
```

## Step 3: Execute Git Commands

Copy and execute these commands **one at a time** (replace YOUR-USERNAME and YOUR-REPO-NAME):

### Initialize Git Repository
```bash
git init
```
Expected output: `Initialized empty Git repository...`

### Add All Files to Staging
```bash
git add .
```
This stages all files except those in `.gitignore`

### Verify What Will Be Committed
```bash
git status
```
**Important**: Review the output. Ensure:
- ✅ You see source files, pom.xml, README.md, SQL files
- ❌ You do NOT see .env, target/, .idea/, or any files with passwords

If you see `.env` or other sensitive files:
```bash
git reset
# Then fix .gitignore and try git add . again
```

### Create Initial Commit
```bash
git commit -m "Initial commit: SubTrack subscription management system"
```
Expected output: `XX files changed, XXXX insertions(+)`

### Rename Branch to Main
```bash
git branch -M main
```

### Add GitHub Remote
Replace `YOUR-USERNAME` with your GitHub username and `YOUR-REPO-NAME` with your repository name:
```bash
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPO-NAME.git
```

**Example:**
```bash
git remote add origin https://github.com/johnsmith/SubTrack.git
```

### Verify Remote URL
```bash
git remote -v
```
You should see your GitHub repository URL

### Push to GitHub
```bash
git push -u origin main
```

You'll be prompted for credentials:
- **Username**: Your GitHub username
- **Password**: Your GitHub Personal Access Token (not your account password)

**Note**: If you don't have a Personal Access Token:
1. Go to GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Click "Generate new token (classic)"
3. Select scopes: `repo` (full control)
4. Copy the token and use it as password

## Step 4: Verify Upload

1. Go to your GitHub repository in browser
2. Refresh the page
3. Verify files are present:
   - ✅ All source code files
   - ✅ README.md displays on repository homepage
   - ✅ pom.xml, SQL files, JSP files
   - ✅ .gitignore
   - ✅ .env.example

4. Verify sensitive files are ABSENT:
   - ❌ .env (must NOT be present)
   - ❌ target/ directory
   - ❌ .idea/ directory
   - ❌ Any .log files

## Step 5: Configure Repository (Optional but Recommended)

### Add Topics (for discoverability)
1. On your repository page, click "About" (⚙️ icon, top right)
2. Add topics:
   - `spring-boot`
   - `java`
   - `mysql`
   - `spring-security`
   - `spring-mvc`
   - `jsp`
   - `subscription-management`
   - `spring-data-jpa`
   - `hibernate`
3. Save changes

### Update Repository Description
In the "About" section, add:
> Smart subscription management system built with Spring Boot, Spring Security, and MySQL. Features user authentication, dashboard analytics, CRUD operations, payment tracking, and secure per-user data isolation.

### Add Website (Optional)
If you deploy the project, add the live URL here

## Step 6: Share Your Repository

Your repository is now live! Share it:
- **Portfolio**: Add link to your resume/CV
- **LinkedIn**: Share in projects section
- **Email**: Share with recruiters or professors
- **README Badge**: Add a star badge (optional)

**Repository URL format:**
```
https://github.com/YOUR-USERNAME/YOUR-REPO-NAME
```

## Common Issues and Solutions

### Issue: "Support for password authentication was removed"
**Solution**: Use a Personal Access Token instead of password
1. GitHub → Settings → Developer settings → Personal access tokens
2. Generate new token with `repo` scope
3. Use token as password when pushing

### Issue: "Permission denied (publickey)"
**Solution**: Use HTTPS URL (not SSH) as shown above
```bash
# Check current remote
git remote -v

# If it shows SSH (git@github.com), change to HTTPS:
git remote set-url origin https://github.com/YOUR-USERNAME/YOUR-REPO-NAME.git
```

### Issue: ".env file appears in git status"
**Solution**: 
```bash
# Remove from staging
git reset .env

# Verify .gitignore includes .env
# Then try again:
git add .
git commit -m "Initial commit: SubTrack subscription management system"
```

### Issue: "Target directory appears on GitHub"
**Solution**: Remove from repository
```bash
# Remove target/ from tracking
git rm -r --cached target/

# Commit the removal
git commit -m "Remove target directory from tracking"

# Push update
git push origin main
```

### Issue: "Failed to push"
**Solution**: Make sure you created an empty repository (no README or .gitignore on GitHub)
If you accidentally initialized with files:
```bash
git pull origin main --rebase
git push origin main
```

## Making Future Changes

After initial upload, to push new changes:

```bash
# Check what changed
git status

# Stage specific files
git add path/to/changed/file.java

# Or stage all changes
git add .

# Commit with descriptive message
git commit -m "Add feature: payment history export"

# Push to GitHub
git push origin main
```

## Branch Strategy (Optional)

For safer development:

```bash
# Create feature branch
git checkout -b feature/new-feature

# Make changes, commit
git add .
git commit -m "Implement new feature"

# Push branch
git push origin feature/new-feature

# Then create Pull Request on GitHub
```

## Final Checklist

Before considering upload complete:

- [ ] Repository is accessible on GitHub
- [ ] README.md displays correctly on homepage
- [ ] All source files are present
- [ ] .env is NOT present
- [ ] target/ directory is NOT present
- [ ] .idea/ directory is NOT present
- [ ] Repository has description and topics
- [ ] You can clone it to verify: `git clone <your-repo-url>`

## Security Reminder

**Never commit these files:**
- `.env` (actual credentials)
- Any file containing passwords
- Database dumps with real data
- API keys or secrets

**Always commit these files:**
- `.env.example` (template only)
- `.gitignore`
- Source code
- Documentation

---

## Success! 🎉

Your SubTrack project is now on GitHub and ready to be shared with:
- Recruiters and employers
- Academic evaluators
- Collaborators
- Open source community

**Next Steps:**
1. Add GitHub repository link to your resume
2. Share on LinkedIn
3. Continue developing and pushing updates
4. Consider adding a demo video or screenshots to README

**Repository URL:** `https://github.com/YOUR-USERNAME/YOUR-REPO-NAME`

---

**Need Help?**
- GitHub Docs: https://docs.github.com
- Git Documentation: https://git-scm.com/doc
- Stack Overflow: Search for specific error messages
