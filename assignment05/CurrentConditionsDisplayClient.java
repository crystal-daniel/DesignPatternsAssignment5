import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class CurrentConditionsDisplayClient {

	public static void main(String[] args) {
		float temperature;
		float humidity;

		if (args.length != 2) {
			System.err.println("Usage: java CurrentConditionsDisplayClient <location> <port number>");
			System.exit(1);
		}

		int portNumber = Integer.parseInt(args[1]);
		String location = args[0];
		try (	var socket = new Socket(location, portNumber);
				var out = new PrintWriter(socket.getOutputStream(), true);
				var in = new DataInputStream(socket.getInputStream())) {
			// identify as a CurrentConditions client
			out.println("0");
			while(true) {
				// update: the server sends temperature then humidity
				temperature = in.readFloat();
				humidity = in.readFloat();
				// display
				System.out.println("Current conditions: " + temperature
					+ "F degrees and " + humidity + "% humidity");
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
