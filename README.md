# Docker development environments

Ready-to-use development workspaces for .NET, Java, Python, Rust, Go, Node.js,
and C/C++. Each stack lives in its own folder and runs in a separate Docker
container, keeping its SDKs, compilers, editors, and dependencies off your host.

Every language environment includes a full Python 3 installation with pip, venv,
uv and uvx, plus Git, Git LFS, Terraform, OpenCode, Claude Code CLI, OpenAI Codex CLI,
an optional browser-based VS Code editor (code-server), and configuration for
connecting desktop Microsoft VS Code. Browser mode is the default; desktop mode
keeps the development container running without starting code-server.
You can run environments independently or alongside one another.

## Requirements

- Docker Desktop on macOS/Windows, or Docker Engine on Linux.
- Docker Compose 2.17 or newer and BuildKit, for shared build contexts and `docker compose up --wait`.
- A browser for browser mode.
- Microsoft VS Code with the **Dev Containers** extension for desktop mode.
- Bash for `start.sh` (WSL or a Bash-compatible shell on Windows).
- An internet connection for the initial image build and tool/extension downloads.

## Quick start

```sh
git clone https://github.com/bee-raph/dev-environments.git
cd dev-environments/dev/python
./start.sh --browser
# Or use only host VS Code:
# ./start.sh --desktop
```

Choose any environment folder under `dev/` instead of `python`. `./start.sh`
reuses the mode saved in `.env`; a fresh environment defaults to browser mode.
Alternatively, prepare `.env` from `.env.example` and use
`docker compose up -d --build --wait`. On Linux, set `DEV_UID`/`DEV_GID` yourself
when copying the example; automatic host-ID selection only happens when the
launch script creates `.env`.

The launch script creates the source folder and an optional `.env` configuration,
builds the image, starts the container, and waits for the selected editor mode to become healthy.
The initial build can take several minutes; subsequent launches reuse the image
layers and persistent caches.

## Available environments

| Folder | Main tools | Browser editor (browser mode) | Application host port | Frontend host port |
| --- | --- | --- | --- | --- |
| [dev/dotnet](dev/dotnet/README.md) | .NET 10 SDK, ASP.NET Core, EF CLI, Node.js | [8080](http://localhost:8080) | 5000 | 5173 |
| [dev/dotnet11](dev/dotnet11/README.md) | .NET 11 SDK, ASP.NET Core, EF 11 CLI, Node.js | [8088](http://localhost:8088) | 5001 | 5180 |
| [dev/java](dev/java/README.md) | JDK 27, Maven, Gradle, Node.js | [8082](http://localhost:8082) | 8081 | 5174 |
| [dev/python](dev/python/README.md) | Python 3.14, uv, pytest, Ruff, mypy | [8083](http://localhost:8083) | 8000 | 5175 |
| [dev/rust](dev/rust/README.md) | Stable Rust, Cargo, rustfmt, Clippy | [8084](http://localhost:8084) | 8001 | 5176 |
| [dev/go](dev/go/README.md) | Go 1.27, gopls, Delve, Staticcheck | [8085](http://localhost:8085) | 8002 | 5177 |
| [dev/nodejs](dev/nodejs/README.md) | Node.js 26, npm, pnpm, Yarn, TypeScript | [8086](http://localhost:8086) | 3000 | 5178 |
| [dev/cpp](dev/cpp/README.md) | GCC, Clang, CMake, Ninja, GDB/LLDB, Conan | [8087](http://localhost:8087) | 8003 | 5179 |

See each environment's README for the complete tool list and stack-specific commands.
Java also publishes debugger port 5005. Frontend port mappings are provided in
all environments; Node.js tooling is bundled in .NET, Java, and Node.js.

## How the folders work

The repository is organized by environment type:

```text
dev/        Language development environments: dotnet, dotnet11, java, python, rust, go, nodejs, cpp
services/   Databases and messaging: mysql, postgresql, sqlserver, redis, rabbitmq, mongodb, kafka, azure-sql-edge
cloud/      Cloud emulators: floci-aws, floci-azure, floci-gcp
```

Run `./start.sh` inside the individual environment folder, such as
`dev/python`, `services/mongodb`, or `cloud/floci-aws`.

Each environment's `compose.yaml` supplies `dev/common` as the `dev_common`
additional build context. Keep the repository layout and build through Compose;
a standalone copy of a language folder or bare `docker build .` omits that
shared installer context. Image and runtime defaults are configured values,
not guarantees that a language's selected major is its newest release.

Each language environment contains:

```text
Dockerfile                    SDKs, tools, editor and bundled extensions
compose.yaml                  Container, ports, source mount and persistent volumes
start.sh                      Build and launch helper
entrypoint.sh                 Mode selection, readiness and browser extension seeding
.env.example                  Optional port, image and user-ID configuration
.devcontainer/devcontainer.json  Desktop VS Code connection settings
src/                          Your source code, stored on the host
README.md                     Environment-specific instructions
```

The host `src/` directory is bind-mounted at `/workspace/src` in the container.
Edits from either editor or the host appear in the same files immediately.
Clone application repositories into `src/`, or place your existing projects
there. Each application can retain its own Git repository independently of
this environment configuration repository. Do not commit application code into
this repository unless that is intentional.

Docker named volumes retain editor settings/extensions, Git configuration, and
language package/build caches and OpenCode data when containers are replaced. Each environment
has its own Compose project name, network, and volumes. Containers run as a
non-root `developer` user. On Linux, the launch script uses the host UID/GID
when creating `.env`, allowing writes to the source mount.

## Connect desktop Microsoft VS Code

1. Start the desired environment using `./start.sh --desktop`. Use browser mode
   if you also want code-server running.
2. Install Microsoft VS Code on the host and install **Dev Containers**
   (`ms-vscode-remote.remote-containers`).
3. Open the environment folder, such as `dev-environments/dev/python`, in VS Code.
   Open the folder containing `.devcontainer`, rather than only `src`.
4. Open the Command Palette and select **Dev Containers: Reopen in Container**.
5. VS Code connects to the Compose `dev` service and opens `/workspace/src`.
   The environment's configured language extensions install automatically.

The desktop editor UI runs on your host. Its terminal, language servers,
debuggers, builds, and remote extensions run inside the container. Confirm the
remote connection in VS Code's lower-left corner; terminal commands such as
`python --version`, `go version`, or `dotnet --version` use container tools.
Closing VS Code leaves the container running. Stop it with Compose when finished.

Desktop VS Code uses Microsoft's Marketplace. The browser editor uses Open VSX
and maintains its own extension installation. Settings and available extensions
may differ between the editors; both edit the same mounted source files.

## Connect through a browser

Run `./start.sh --browser`, then open the environment's editor URL from the table above.
The editor opens `/workspace/src`. Use its integrated terminal to clone
repositories, install project dependencies, run tests, and start applications.

## Run and access applications

Application servers must listen on a published **container** port and bind to
`0.0.0.0` inside the container so Docker can forward traffic:

| Environment | Application container port | Default host URL |
| --- | --- | --- |
| .NET 10 | 5000 | http://localhost:5000 |
| .NET 11 | 5000 | http://localhost:5001 |
| Java | 8081 | http://localhost:8081 |
| Python | 8000 | http://localhost:8000 |
| Rust | 8000 | http://localhost:8001 |
| Go | 8000 | http://localhost:8002 |
| Node.js | 8000 | http://localhost:3000 |
| C/C++ | 8000 | http://localhost:8003 |

For example, a Node.js application that reads `PORT` can be launched with
`PORT=8000 npm run dev`. For Vite, use
`npm run dev -- --host 0.0.0.0 --port 5173` and open the host frontend port
listed above. Container port 8080 is reserved for the editor.

Infrastructure services are available in separate folders; see the section below.
They share the `dev-services` network and can be connected to development
containers without combining their lifecycles.

## Configure Git

Run inside the container terminal:

```sh
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
```

Global Git configuration persists in `developer-config` at `.config/git`.
Configure credentials inside the environment; host SSH keys and Git credentials
are not automatically mounted. Other tools' persistence depends on the paths
listed in [CLI credentials](#cli-credentials-and-persistence).

## Configure and maintain an environment

Run these commands from the chosen environment folder:

```sh
# On a fresh checkout only: customize ports and base image before launch.
# Do not overwrite an existing .env:
cp .env.example .env
# Edit .env, then start:
./start.sh

# View logs or open a terminal:
docker compose logs -f dev
docker compose exec dev bash

# Stop; resume with ./start.sh:
docker compose stop

# Remove the container and network, preserving settings/caches:
docker compose down

# Download newer base-image patches and refresh installed tools:
docker compose build --pull --no-cache
./start.sh
```

`.env` is excluded from Git and the Docker build context. Runtime major versions
are selected in the Dockerfile and Compose defaults. Values already set in
`.env` take precedence over new defaults. To adopt an updated default, update
or remove the corresponding image or tool version override. Java's Maven and
Gradle versions can also be configured there. Use project dependency files and
lockfiles for application reproducibility.

`docker compose down --volumes` removes persistent editor settings and caches.
Source files in the host `src/` folder remain. Unmounted container files,
manual package/tool installations and running processes are lost on replacement,
including a mode change. Add permanent tools to the Dockerfile. Desktop VS Code's
remote server/extensions directory is not mounted; extensions declared in
`.devcontainer` can be installed again on a new container.

## Security

**Use these environments on your local machine only.** Published ports bind to
`127.0.0.1`. Keep that binding and do not expose the editors, application ports,
or debugger ports to the internet or an untrusted network. These configurations
are development workspaces and are not designed for shared or production hosting.
Rust, Go, and C/C++ containers enable `SYS_PTRACE` to support debugging.

## Database and messaging services

Each folder under `services/` contains Compose configuration, a launch script, an example
configuration and service-specific documentation. These run independently of
the language environments and retain their data in named volumes.

| Folder | Host endpoint | Developer permissions |
| --- | --- | --- |
| [services/mysql](services/mysql/README.md) | localhost:3306 | Global administrator with grant rights |
| [services/postgresql](services/postgresql/README.md) | localhost:5432 | Superuser |
| [services/sqlserver](services/sqlserver/README.md) | localhost:1433 | sysadmin; x64 Developer edition |
| [services/azure-sql-edge](services/azure-sql-edge/README.md) | localhost:1434 | sysadmin; native ARM64/AMD64 legacy SQL Edge |
| [services/redis](services/redis/README.md) | localhost:6379 | All commands, keys and channels |
| [services/rabbitmq](services/rabbitmq/README.md) | localhost:5672; UI localhost:15672 | Administrator and full resource access |
| [services/mongodb](services/mongodb/README.md) | localhost:27017 | Root administrator |
| [services/kafka](services/kafka/README.md) | Kafka localhost:9092–9094; UI localhost:8090; schemas localhost:18081; Connect localhost:18083 | Developer administrator across the stack |

Run `./start.sh` inside a service folder. The script creates `.env` with generated
credentials, creates the shared `dev-services` network, and waits for readiness.
Every service uses username **developer** and stores its password under
`DEVELOPER_PASSWORD` in its own `.env`. MySQL, SQL Server and SQL Edge also store separate
bootstrap administrator passwords. Actual `.env` files are excluded from Git.

To connect a running language environment, run this from its folder:

```sh
docker network connect dev-services "$(docker compose ps -q dev)"
```

Connect applications using the service hostname (`mysql`, `postgresql`,
`sqlserver`, `azure-sql-edge`, `redis`, `rabbitmq`, `mongodb`, or `kafka`) and its standard port. Repeat the network
attachment when recreating the development container, or declare `dev-services`
as an external network in that environment's Compose configuration.

For MySQL/PostgreSQL/MongoDB, credentials are initialized only for fresh data volumes.
Editing `.env` does not rotate existing credentials. SQL Server and RabbitMQ
launch scripts synchronize developer credentials; Redis reads them at startup. Service READMEs
explain password changes, persistence, connection details, and SQL Server setup.

To refresh an existing database, messaging, or emulator stack that uses
prebuilt images, run `docker compose pull` from its folder, then rerun its
normal `./start.sh` command. Review the upstream upgrade notes before refreshing
services with existing data. Azure SQL Edge uses a local build, so refresh it
with `docker compose build --pull` before rerunning `./start.sh`.

## Local cloud emulators

| Folder | Local endpoint | Purpose |
| --- | --- | --- |
| [cloud/floci-aws](cloud/floci-aws/README.md) | localhost:4566 | Local AWS APIs |
| [cloud/floci-azure](cloud/floci-azure/README.md) | localhost:4577 | Local Azure APIs |
| [cloud/floci-gcp](cloud/floci-gcp/README.md) | localhost:4588 | Local GCP APIs |

Run `./start.sh` in each folder under `cloud/`. These emulators share `dev-services` with the other database services and persist state in named volumes. Each README explains client configuration. Floci uses local cloud SDK identities rather than database administrator accounts. Its optional `./start.sh --docker` mode enables runtime containers through the host Docker engine; see the security implications in each README. Use these services on your local machine only.

## AI coding assistants

All eight environments include `claude`, `codex`, and `opencode`, installed as
`developer`. Run them from your project folder in either editor's container
terminal and configure your own account/provider. For Codex's container sign-in,
use `codex login --device-auth` and complete the link/code flow in your host
browser; account/workspace permission for device sign-in may be needed. Run
`claude` or `opencode` and follow the tool's sign-in/provider setup.

`CODEX_HOME` is `.config/codex`, `CLAUDE_CONFIG_DIR` is `.config/claude`, and
OpenCode settings use `.config/opencode`: these are inside `developer-config`.
OpenCode's `.local/share/opencode` data has its own `opencode-data` volume.
No provider credentials are included in images or mounted from the host by these Compose files. Deleting
these volumes deletes the corresponding settings, sessions and stored credentials.
Native CLI binaries live outside the mounted settings paths and are installed
again when the image is rebuilt. AI editor extensions are not bundled.

## CLI credentials and persistence

| Tool/data | Default container location | Persisted by this configuration? |
| --- | --- | --- |
| Git global configuration | `~/.config/git/config` | Yes, `developer-config` |
| GitHub CLI configuration | `~/.config/gh` | Yes, `developer-config` |
| Google Cloud CLI configuration | `~/.config/gcloud` | Yes, `developer-config` |
| Codex / Claude / OpenCode settings | `~/.config/codex`, `~/.config/claude`, `~/.config/opencode` | Yes, `developer-config` |
| OpenCode data | `~/.local/share/opencode` | Yes, `opencode-data` |
| AWS config/credentials | `~/.aws` | No |
| Azure CLI configuration | `~/.azure` | No |
| code-server settings/extensions | `~/.local/share/code-server` | Yes, `editor-data` |
| Desktop VS Code remote server/extensions | `~/.vscode-server` | No |

These are the defaults; custom CLI settings can select different paths. To use
mounted paths for AWS/Azure in your current container terminal, set them before
signing in or configuring credentials:

```sh
export AZURE_CONFIG_DIR="$HOME/.config/azure"
export AWS_CONFIG_FILE="$HOME/.config/aws/config"
export AWS_SHARED_CREDENTIALS_FILE="$HOME/.config/aws/credentials"
mkdir -p "$HOME/.config/azure" "$HOME/.config/aws"
```

The files persist there, but terminal exports do not persist into new terminals.
Repeat the exports or add the variables to your Compose service environment for
a lasting selection. Do not commit credentials to the repository. These Compose files do not automatically mount host credential folders or SSH
keys, or forward cloud credential environment variables. Host IDE authentication
integrations are separate from this configuration. Named volumes are local persistence, not backups.

## Kafka stack

`services/kafka` provides three replicated KRaft brokers, Kafbat UI, a Karapace schema registry, and Kafka Connect. Run `./start.sh` in that folder, then open http://localhost:8090 and sign in as `developer` using its generated `.env` password. Host clients use `localhost:9092,localhost:9093,localhost:9094`; development containers on `dev-services` use `kafka:9092,kafka-2:9092,kafka-3:9092`. All brokers require SASL/PLAIN credentials. The [Kafka README](services/kafka/README.md) covers schemas, connectors, .NET client settings, persistence, security, and the included `./smoke-test.sh`.

## Native SQL Edge compatibility service

[services/azure-sql-edge](services/azure-sql-edge/README.md) builds from `mcr.microsoft.com/azure-sql-edge:latest`, which currently offers native ARM64 and AMD64 images. Run `./start.sh` there; connect on host `localhost,1434` or container hostname `azure-sql-edge,1433`, using database `app` and the generated developer administrator credentials. A native Go-based `sqlcmd` handles health checks and login setup. SQL Edge and its ARM64 support are retired; this is a legacy local compatibility service, with limitations documented in its README.

## Python tooling in every development environment

All development images include Python, pip, venv, development headers, and `uv`/`uvx`. The Python-specific environment uses the full official Python 3.14 image; other stacks use the Python version supplied by their Debian/Ubuntu base. Standalone uv binaries come from Astral's official multi-architecture image. pip and uv caches have dedicated persistent volumes in every environment.

Create a project `.venv` inside your mounted source folder with `python -m venv .venv`, activate it, then install dependencies using pip or `uv pip`. For uv-managed projects, use `uv sync`. Install project packages as the developer user into project environments. Rebuild your chosen environment using `docker compose build --pull --no-cache`, then `./start.sh` to use these changes. If your existing Python `.env` explicitly selects a slim image, change `BASE_IMAGE` to `python:3.14-bookworm` for the full base image.

## .NET 11 environment

`dev/dotnet11` copies the .NET environment with the stable .NET 11 SDK and EF CLI. Its editor is http://localhost:8088, application port is 5001, and frontend port is 5180. It includes the same Python, uv, AI CLIs, Node.js, Git and desktop VS Code support, with separate source and named volumes. If an existing `.env` still pins RC3, remove the overrides or set `DOTNET_IMAGE=mcr.microsoft.com/dotnet/sdk:11.0` and `EF_VERSION=11.*` in its `.env`, then rebuild with `docker compose build --pull --no-cache` and launch with `./start.sh`. See its [README](dev/dotnet11/README.md) for project SDK/package migration details.

Every development environment also includes upstream Git, GitHub CLI, Azure CLI, AWS CLI v2, Google Cloud CLI, and Terraform CLI. These and the coding CLIs resolve their current releases at build time; use `docker compose build --pull --no-cache` and `./start.sh` from the chosen environment to refresh them. The shared installer accepts Linux ARM64 and AMD64; compatible base images select the host architecture by default.

## Terraform CLI

All eight development environments include HashiCorp Terraform CLI. The shared installer selects the latest stable release at build time, downloads the native ARM64 or AMD64 archive, and verifies its SHA-256 checksum. Run `terraform init`, `terraform validate`, and `terraform plan` from your project folder in the container terminal. Cloud credentials are configured separately using the installed provider CLIs or environment variables. Rebuild with `docker compose build --pull --no-cache`, then run `./start.sh` to refresh the installed release.

## Choose browser or desktop-only editing

All eight development environments use the same image and Compose project for
both modes; no folders or source trees need to be duplicated:

```sh
./start.sh --browser  # Save EDITOR_MODE=browser; run code-server
./start.sh --desktop  # Save EDITOR_MODE=desktop; run the keep-alive process
./start.sh            # Reuse the saved mode; browser on a fresh checkout
```

| Behavior | Browser | Desktop |
| --- | --- | --- |
| Main process, under tini | code-server | `sleep infinity` |
| Browser editor | Running | Not started |
| Desktop VS Code / Dev Containers | Available | Available |
| Health check | Browser HTTP endpoint | Desktop startup marker |
| Application/frontend/debug mappings | Available | Available |
| SDKs, CLI tools, mounted source and named volumes | Shared | Shared |

`start.sh` writes the choice to `.env`, then calls Compose with `--build --wait`.
An exported `EDITOR_MODE` takes precedence over `.env`, following Compose's normal
variable handling. Switching to a different mode changes container environment
settings, so Compose recreates the container. Running shells, app servers and
other processes stop, and unmounted files are lost. Source bind mounts and named
volumes survive. The switch itself needs no different image, although `--build`
still runs and can reuse unchanged build layers. Re-selecting the existing mode
with an unchanged configuration does not inherently require recreation.

In desktop mode, open the environment folder in host VS Code and choose
**Dev Containers: Reopen in Container**. The existing Dev Container configuration
uses the same Compose file and saved mode. The code-server package remains
installed, and its localhost port mapping remains reserved, but no browser editor
is listening. Application ports remain available for servers you start yourself.
Closing host VS Code leaves the container running.

Browser extension seeding runs only in browser mode and only once per
`editor-data` volume. A newer image does not automatically replace that volume's
existing browser extensions. Update them in the browser editor, or deliberately
reset/reseed the editor volume if you want a fresh bundled set. Desktop extensions
are managed separately. Manual `dev-services` network attachments must be repeated
after recreation, including mode switches, unless declared in Compose.

Use these environments on your local machine only. Desktop mode does not create
a new security boundary around Docker access or application servers.
