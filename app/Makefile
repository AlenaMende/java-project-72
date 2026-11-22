setup: build-css
	./gradlew installDist

build: setup

build-css:
	npm ci
	npm run build:css

render-start: setup
	java -jar build/libs/app-1.0-SNAPSHOT-all.jar

start:
	npx --no concurrently --kill-others --names css,app \
		"npm run watch:css" \
		"APP_ENV=development ./gradlew run"
