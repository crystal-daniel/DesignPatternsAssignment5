import java.io.IOException;
import java.io.ObjectInputStream;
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
				var inObj = new ObjectInputStream(socket.getInputStream())) {
			float[] values;
			while((values = (float[])inObj.readObject()) != null) {
				// update
				lastPressure = currentPressure;
				currentPressure = values[WeatherData.PRESSURE];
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
		} catch (IOException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}
}
