# Chronology

A daily game: put five Swiss events in date order.

> **Status:** first version, at https://helvetigames.ch/chronology/, next to [Swiss Time Guess](https://github.com/MartinSalm/swiss-time-guess).

## The game

Every day, everyone gets the same five events from Swiss history, politics and culture, shuffled. Put them in date order and submit. Cards in the right place lock; move the others and try again, as many times as needed. Fewer tries rank higher on the day's leaderboard.

At the end, each card shows its date, a few sentences about the event, and its source.

## Run it locally

Needs Docker.

```bash
docker compose --profile app up -d --build
```

Then open http://localhost:8001. There is one round per day; `./scripts/replay.sh` erases the local games and gives today a new round.

For development, with Java 21 and Node 26:

```bash
docker compose up -d postgres
(cd backend && SPRING_PROFILES_ACTIVE=schedule-rounds ./mvnw spring-boot:run)  # once a week
(cd backend && ./mvnw spring-boot:run)
(cd frontend && npm ci && npm start)                                         # http://localhost:4200
(cd backend && ./mvnw verify)                                                # tests, need Docker
```

## Run it on a local Kubernetes cluster

On the kind cluster of [Swiss Time Guess](https://github.com/MartinSalm/swiss-time-guess#run-it-on-a-local-kubernetes-cluster), with cloud-provider-kind running. The manifests are in [k8s/](k8s/): `base` is the game without a database, `local` adds one for kind, `online` points to the shared database of the server.

```bash
docker build -t chronology-backend:0.1.0 backend
docker build -t chronology-frontend:0.1.0 frontend
kind load docker-image chronology-backend:0.1.0 chronology-frontend:0.1.0 --name swiss-time-guess

kubectl create namespace chronology
kubectl -n chronology create secret generic database --from-literal=password="$(openssl rand -base64 24)"
kubectl apply -k k8s/local
kubectl -n chronology create job first-run --from=cronjob/schedule-rounds

# The address to open in the browser: Chronology has its own Gateway, so its own port
kubectl -n chronology get gateway gateway -o jsonpath='{.status.addresses[0].value}{"\n"}'
docker ps --format '{{.Names}} {{.Ports}}' | grep kindccm
```

Both games run side by side: each pod looks up short names like `backend` in its own namespace first. The `schedule-rounds` CronJob runs every night at 01:30, Swiss time.

## Online

The game runs in the namespace `chronology` of the shared k3s server made in [portfolio-infra](https://github.com/MartinSalm/portfolio-infra), at https://helvetigames.ch/chronology/. The route removes `/chronology` before the request reaches the pods. Its database lives in the shared PostgreSQL of the server, in the namespace `databases`.

Every merge to `main` builds the images for ARM, publishes them on GHCR, and commits their tag in [k8s/online](k8s/online). Argo CD, in the cluster, watches that folder and applies what changed. CI has no access to the cluster.

Once, from portfolio-infra, before the first deploy: the namespace, the Argo CD Application and the database, whose password goes into the Secret `database`.

```bash
kubectl --context portfolio apply -f cluster/sites/chronology.yaml
./scripts/add-database.sh chronology chronology
```

Then, after the first deploy, the first rounds (afterwards the CronJob schedules them every night at 01:30):

```bash
kubectl --context portfolio -n chronology create job first-run --from=cronjob/schedule-rounds
```

## The deck

The events are in [backend/src/main/resources/deck.yaml](backend/src/main/resources/deck.yaml): a date, a title and a few sentences in four languages, and the page the date comes from. A test checks every event when the backend builds: all four languages, a valid date, a title that doesn't give the year away, and enough events in each era to fill a year of rounds.

A day has three events from one era and one from two others, never two of the same year. The eras: before 1800, 1800–1944, 1945–1989, 1990 to today.
