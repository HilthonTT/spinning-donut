# spinning-donut

A spinning ASCII donut rendered in the terminal, written in Java.

![Spinning ASCII donut](assets/donut.gif)

## Running

Requires Java 17 or later. From the repository root:

```sh
./mvnw package
java -jar target/spinning-donut-1.0.0-SNAPSHOT.jar
```

On Windows, use `mvnw.cmd package` instead of `./mvnw package`. The Maven wrapper downloads Maven the first time, so you don't need to install it.

The donut is 35 rows tall, so make the terminal window at least that high.

Press `Ctrl+C` to stop.

## Project layout

```
src/main/java/io/github/hilthontt/donut/
  Donut.java       renders one frame of the torus
  Main.java        terminal loop: draws frames until stopped
src/test/java/io/github/hilthontt/donut/
  DonutTest.java   checks frame size, characters and clipping
```

## Credits

The math and the original idea come from Andy Sloane's article [Donut math: how donut.c works](https://www.a1k0n.net/2011/07/20/donut-math.html).
