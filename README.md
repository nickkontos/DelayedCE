# DelayedCE

Runs ConditionalEvents call events after a short delay so vanilla messages appear first
Handles advancements, deaths, joins and quits

Build with Java 21 or later and Maven. First install your ConditionalEvents jar into the local Maven cache:

```sh
mvn install:install-file -Dfile=/path/to/ConditionalEvents.jar -DgroupId=local.conditional-events -DartifactId=conditionalevents -Dversion=4.80.3 -Dpackaging=jar -DgeneratePom=true
mvn package
```

Copy `target/DelayedCE.jar` into `plugins/` alongside ConditionalEvents
The build is checked against ConditionalEvents 4.80.3

Add the call event names to `plugins/DelayedCE/config.yml`. The example lists are empty
The default delay is one tick. Worlds in `death_skip_worlds` do not trigger death calls

Advancement calls get `advancement_key`, death calls get `cause`

```text
/cedelay reload
```

Reload requires `delayedce.reload`, which defaults to operators
