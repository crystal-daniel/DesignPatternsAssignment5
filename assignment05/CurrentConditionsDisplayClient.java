import java.io.IOException;
import java.io.ObjectInputStream;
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
				var inObj = new ObjectInputStream(socket.getInputStream())) {
			float[] values;
			while((values = (float[])inObj.readObject()) != null) {
				// update
				temperature = values[WeatherData.TEMP];
				humidity = values[WeatherData.HUMIDITY];
				// display
				System.out.println("Current conditions: " + temperature
					+ "F degrees and " + humidity + "% humidity");
			}
		} catch (UnknownHostException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}
}
