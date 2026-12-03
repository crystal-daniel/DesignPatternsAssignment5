import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Arrays;

public class DisplayClient {

	public static void main(String[] args) {
		float currentPressure = 29.92f;  
		float lastPressure;
		float maxTemp = -200.0f;
		float minTemp = 200;
		float tempSum = 0.0f;
		int numReadings = 0;

		if (args.length != 2) {
			System.err.println("Usage: java Client <location> <port number>");
			System.exit(1);
		}

		int portNumber = Integer.parseInt(args[1]); 
		String location = args[0];
		try (	var socket = new Socket(location, portNumber);
				var inObj = new ObjectInputStream(socket.getInputStream())) {
			float[] values;
			while((values = (float[])inObj.readObject()) != null) {
				System.out.println("Temperature = " + values[WeatherData.TEMP]);
				System.out.println("Humidity = " + values[WeatherData.HUMIDITY]);
				System.out.println("Pressure = " + values[WeatherData.PRESSURE]);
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

