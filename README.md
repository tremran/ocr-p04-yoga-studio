# Yoga

To see more info check the [README for front](./front/README.md) or [README for back](./back/README.md)

## Start the project

```bash
# clone the project
git clone https://github.com/tremran/ocr-p04-yoga-studio
# in a first terminal start the back
cd back
mvn spring-boot:run
# in a second terminal start the front
cd front
# install dependencies
npm install
# run the front
npm run start
# access your app on http://localhost:4200
```

### Test

#### E2E

Launching e2e test from front:

```bash
# get into front folder
cd front
# run e2e tests
npm run e2e
# Generate coverage report from e2e test results
npm run e2e:coverage
```

#### Unitary test

##### FRONT

Launching test with coverage:

```bash
# get in front folder
cd front
# launch tests with code coverage
npm run test
```

##### BACK

```bash
# get in back folder
cd back
# launch unit tests
mvn test
# launch integration tests
mvn -Dtest=*IT test
# launch unit and integration tests
mvn -Dtest=*IT,*Test test

# generate code coverage
mvn jacoco:report

# vérifie le code coverage
mvn jacoco:check

# ouvrir le rapport
xdg-open target/site/jacoco/index.html

# ou vérification en ligne de commande
awk -F, 'NR>1 {im+=$4;ic+=$5;lm+=$8;lc+=$9} END {printf "INSTRUCTIONS: missed=%d covered=%d coverage=%.2f%%\nLINES: missed=%d covered=%d coverage=%.2f%%\n", im, ic, ic/(im+ic)*100, lm, lc, lc/(lm+lc)*100}' target/site/jacoco/jacoco.csv
```