import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.Arrays;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ServerThread extends Thread {
	// Client type identifiers sent by the clients as their first text message
	public static final String CURRENT_CONDITIONS = "0";
	public static final String FORECAST = "1";
	public static final String STATISTICS = "2";

	private Socket sensorSocket;
	private ClimateServer server;
	private ReentrantLock lock;
	private Condition signal;
	public ServerThread (ReentrantLock lockIn, Condition signalIn, ClimateServer serverIn, Socket socket) {
		super("SensorServerThread");
		lock = lockIn;
		signal = signalIn;
		server = serverIn;
		sensorSocket = socket;
		System.out.println("build thread");
	}
	public void run() {
		System.out.println("run thread");
		try {
			// The client first identifies itself with a text message
			var in = new BufferedReader(new InputStreamReader(sensorSocket.getInputStream()));
			String clientType = in.readLine();
			if (clientType == null) {
				System.err.println("Client disconnected before identifying itself");
				return;
			}
			clientType = clientType.trim();
			if (!clientType.equals(CURRENT_CONDITIONS) && !clientType.equals(FORECAST)
					&& !clientType.equals(STATISTICS)) {
				System.err.println("Unknown client type: " + clientType);
				sensorSocket.close();
				return;
			}
			System.out.println("client type " + clientType);

			var out = new DataOutputStream(sensorSocket.getOutputStream());
			while(true) {
				System.out.println("thread next loop");
				lock.lock();
				try {
		            signal.await();
		        } catch (InterruptedException e) {
					e.printStackTrace();
				} finally {
		            lock.unlock();
		        }
				float[] values = server.getValues();
				if (values == null) {
					continue; // woke up before any data was produced
				}
				// Send only the data relevant to this client type
				switch (clientType) {
					case CURRENT_CONDITIONS:
						out.writeFloat(values[WeatherData.TEMP]);
						out.writeFloat(values[WeatherData.HUMIDITY]);
						break;
					case FORECAST:
						out.writeFloat(values[WeatherData.PRESSURE]);
						break;
					case STATISTICS:
						out.writeFloat(values[WeatherData.TEMP]);
						break;
				}
				out.flush();
				System.out.println(clientType + " <- " + Arrays.toString(values));
			}
		} catch (IOException e) {
			System.err.println("Connection to client closed: " + e);
		}
	}
}
