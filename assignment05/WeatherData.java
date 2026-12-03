import java.util.Timer;
import java.util.TimerTask;

public class WeatherData {
	public static int TEMP = 0;
	public static int HUMIDITY = 1;
	public static int PRESSURE = 2;
	private float temperature = 68;
	private float humidity = 40;
	private float pressure = 30;
	private ClimateServer server;
	
	private TimerTask task = new TimerTask() {
		@Override
		public void run() {
			changeMeasurements();
		}
	};
	
	public WeatherData() {
		Timer timer = new Timer();
		int startAfter = 5000; // milliseconds
		int period = 3000; // milliseconds
		timer.schedule(task, startAfter, period);
	}
	
	public void setServer(ClimateServer server) {
		this.server = server;
	}

	public void notifyObservers() {
		System.out.println("call update");
		server.update(temperature, humidity, pressure);
	}
	
	public void changeMeasurements() {
		temperature = modify(temperature); 
		humidity = modify(humidity); 
		pressure = modify(pressure); 
		System.out.println("notifying");
		notifyObservers();
	}

	private float modify(float d) {
		double r = Math.random();
		if(r > 0.6) return (float)(d + 1);
		if(r < 0.4) return (float)(d - 1);
		return d;
	}
}
