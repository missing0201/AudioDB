# Putting AudioDB online for free (Oracle Cloud)

Everything runs on one Linux server with Docker Compose. Caddy serves the website, gets the HTTPS certificate and passes `/api` to the gateway. The databases and services are not reachable from the internet.

This guide uses Oracle's Always Free ARM server. Any other Ubuntu 24.04 server with 8 GB of memory works too: skip step 1 and log in with that provider's user.

## 1. Server

1. Sign up at [Oracle Cloud](https://www.oracle.com/cloud/free/). It asks for a bank card. **Choose the home region carefully:** it can't be changed later, and free servers only exist there.
2. **Compute → Instances → Create instance:**
   - Image: **Canonical Ubuntu 24.04** (the normal one, not Minimal).
   - Shape: **Ampere → VM.Standard.A1.Flex, 2 OCPUs, 12 GB**. That is the whole free allowance.
   - Networking: create a new network with a public subnet, and assign a public IPv4 address.
   - SSH keys: save the private key. You can't download it again.
   - Boot volume: leave the default size.
3. If it says **Out of host capacity**, try another availability domain, or try again later.
4. Open the instance's subnet, then its **security list**, and add two ingress rules: source `0.0.0.0/0`, protocol TCP, destination ports **80** and **443**. Change the existing port 22 rule to your own IP address followed by `/32` if it rarely changes.

You don't need to change the firewall inside Ubuntu: Docker opens the ports it publishes. Don't use `ufw` on Oracle's Ubuntu image.

**Keeping it free:** stay on the Always Free shape and size. Oracle may take back a server that is idle for 7 days, meaning CPU, network *and* memory all under 20%. AudioDB's Java services should use more than 20% of the memory (about 2.4 GB). Check it with `free -m` after a day.

## 2. Address

Either one works. Point it at the server's public IP address.

- **Free:** create a name at [DuckDNS](https://www.duckdns.org), such as `my-audiodb.duckdns.org`, and enter the IP there.
- **Your own domain** (looks better on a CV): add an **A record**. Don't add an AAAA record.

## 3. Auth0

Create a **new tenant** for production, so test users and test settings stay out of it.

1. **Applications → APIs → Create API**, with the identifier `https://audiodb-api`. In its settings, turn on *Enable RBAC*, *Add Permissions in the Access Token* and *Allow Offline Access*.
2. On the API's **Permissions** tab, add `admin:personal-audio`, `admin:player`, `admin:market` and `admin:media`.
3. **User Management → Roles:** create an `admin` role with all four.
4. **Applications → Create Application → Single Page Application.** Put `https://your-address` in *Allowed Callback URLs*, *Allowed Logout URLs* and *Allowed Web Origins*. Leave the *Password* grant off.
5. **Authentication → Social:** for Google login, add your own Google client ID and secret. Auth0's built-in keys are only for testing. Otherwise, turn Google off.

## 4. Install

On your PC, in PowerShell. If it complains that the key's permissions are too open, move the key into your `.ssh` folder.

```powershell
ssh -i path\to\your-key.key ubuntu@your-server-ip
```

Then, on the server, install Docker using the [official Ubuntu steps](https://docs.docker.com/engine/install/ubuntu/#install-using-the-repository), and let your user run it:

```bash
sudo usermod -aG docker ubuntu
exit
```

Log in again, then:

```bash
git clone https://github.com/missing0201/AudioDB.git
git clone https://github.com/missing0201/AudioDB-Frontend.git
cd AudioDB/deploy
cp .env.example .env
chmod 600 .env
nano .env
```

Fill in every value in `.env`, then start everything:

```bash
docker compose up -d --build
```

The first build can take 10 minutes or more, and the services need a few minutes to start. Then open `https://your-address`.

If the page doesn't load, check the security list first, then `docker compose logs web`.

## 5. First admin and demo content

1. Sign up on the site, then give your user the `admin` role in Auth0. Log out and in again.
2. Add product photos in the admin area.
3. Create a seller and a buyer account, post some listings with photos you are allowed to use, and complete one trade so there is a rating to see.
4. For your CV, create one more account for employers with **no admin role**. Anyone who sees the CV can use it, so give it a password you use nowhere else.

The `X-Robots-Tag` line in `Caddyfile` asks search engines not to list the site. Remove it for a public launch.

## Looking after it

Run these from `AudioDB/deploy`.

| Task | Command |
|---|---|
| See what is running | `docker compose ps` |
| Read a service's log | `docker compose logs --tail 100 api-gateway` |
| Memory use | `docker stats --no-stream` |
| Back up now | `bash backup.sh` |

**Update** after pushing new code:

```bash
git -C .. pull
git -C ../../AudioDB-Frontend pull
docker compose up -d --build
docker image prune -f
```

**Back up every night:** run `crontab -e` and add this line. Copy the backups to another computer now and then, because they are lost if the server is.

```
0 3 * * * bash /home/ubuntu/AudioDB/deploy/backup.sh >> /home/ubuntu/audiodb-backup.log 2>&1
```

**Restore on a new server:** do steps 1, 2 and 4, using the same `.env`, but stop before `docker compose up`. Copy the two backup files into `deploy/backups`, then run the commands below. Errors saying a role or database "already exists" are expected.

```bash
docker compose up -d --wait db
gunzip -c backups/db_DATE.sql.gz | docker compose exec -T db psql -q -U postgres
docker compose build
docker compose run --rm -T --no-deps --entrypoint tar media-service -xz -C /data < backups/uploads_DATE.tar.gz
docker compose up -d
```

`docker compose down` is safe. **`docker compose down -v` deletes all the data.**
