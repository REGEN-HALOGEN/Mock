# hadoop3v

The `hadoop3v` terminal tool for hadoop documentation.

Running the tool prints the handbook and saves the same text to ~/hadoopv4.txt, replacing the previous copy if present.

## Build and run

Run from the `maven-central` folder with Maven and JDK 17 or newer. The build uses the Java CLI in `../maven` and the Base64 resource from the Python package in `../bdav-python`.

```sh
mvn clean package
java -jar target/hadoop3v-1.1.0.jar
```

## Publish to Maven Central

1. Use the verified `io.github.regen-halogen` namespace in the Sonatype Central Portal.
2. Set up a GPG signing key and publish its public key to a keyserver supported by Central. Configure the Central Portal user token in your Maven settings under server ID `central`.
3. Run `mvn -Pcentral clean deploy` to sign and upload the release. After validation, publish the deployment in the Central Portal.

The artifact coordinates are `io.github.regen-halogen:hadoop3v:1.1.0`. The Java release is distributed under the [MIT License](LICENSE).
