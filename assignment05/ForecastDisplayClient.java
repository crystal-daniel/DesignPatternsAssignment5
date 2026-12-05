import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class ForecastDisplayClient {

	public static void main(String[] args) {
		float currentPressure = 29.92f;
		float lastPressure;

		if (args.length != 2) {
			System.err.println("Usage: java ForecastDisplayClient <location> <port number>");
			System.exit(1);
		}

		int portNumber = Integer.parseInt(args[1]);
		String location = args[0];
		try (	var socket = new Socket(location, portNumber);
				var out = new PrintWriter(socket.getOutputStream(), true);
				var in = new DataInputStream(socket.getInputStream())) {
			// identify as a Forecast client
			out.println("1");
			while(true) {
				// update: the server sends pressure
				lastPressure = currentPressure;
				currentPressure = in.readFloat();
				// display
				System.out.print("Forecast: ");
				if (currentPressure > lastPressure) {
					System.out.println("Improving weather on the way!");
				} else if (currentPressure == lastPressure) {
					System.out.println("More of the same");
				} else if (currentPressure < lastPressure) {
					System.out.println("Watch out for cooler, rainy weather");
				}
			}
		} catch (UnknownHostException e) {
			e.printStackTrace();
		} catch (EOFException e) {
			System.out.println("Server closed the connection");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
