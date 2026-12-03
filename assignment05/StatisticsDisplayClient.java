import java.io.IOException;
import java.io.ObjectInputStream;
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
				var inObj = new ObjectInputStream(socket.getInputStream())) {
			float[] values;
			while((values = (float[])inObj.readObject()) != null) {
				// update
				float temp = values[WeatherData.TEMP];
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
		} catch (IOException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}
}
