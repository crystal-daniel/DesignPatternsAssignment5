import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class StatisticsDisplayClient {

	public static void main(String[] args) {
		float maxTemp = -200.0f;
		float minTemp = 200;
		float tempSum = 0.0f;
		int numReadings = 0;

		if (args.length != 2) {
			System.err.println("Usage: java StatisticsDisplayClient <location> <port number>");
			System.exit(1);
		}

		int portNumber = Integer.parseInt(args[1]);
		String location = args[0];
		try (	var socket = new Socket(location, portNumber);
				var out = new PrintWriter(socket.getOutputStream(), true);
				var in = new DataInputStream(socket.getInputStream())) {
			// identify as a Statistics client
			out.println("2");
			while(true) {
				// update: the server sends temperature
				float temp = in.readFloat();
				tempSum += temp;
				numReadings++;
				if (temp > maxTemp) {
					maxTemp = temp;
				}
				if (temp < minTemp) {
					minTemp = temp;
				}
				// display
				System.out.println("Avg/Max/Min temperature = " + (tempSum / numReadings)
					+ "/" + maxTemp + "/" + minTemp);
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
