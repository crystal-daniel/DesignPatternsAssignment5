import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ClimateServer {

	private ArrayList<ReentrantLock> locks = new ArrayList<>();
	private ArrayList<Condition> signals = new ArrayList<>();
	private float[] values;

	public void update(float... valuesIn) {
		values = valuesIn;
		for(int i = 0; i < locks.size(); i++) {
			locks.get(i).lock();
			try {
				signals.get(i).signal();
			} finally {
				locks.get(i).unlock();
			}
		}
	}

	public float[] getValues() {
		return values;
	}

	public ClimateServer(WeatherData dataIn, int port) {
		dataIn.setServer(this);
		try (ServerSocket sensorServerSocket = new ServerSocket(port)) {
			while(true) {
				System.out.println("waiting");
				ReentrantLock lock = new ReentrantLock();
				Condition signal = lock.newCondition();
				locks.add(lock);
				signals.add(signal);
				new ServerThread(lock, signal, this, sensorServerSocket.accept()).start();
			}
		} catch (IOException e) {
			System.err.println("ServerTread could not listen on port " + port);
			System.exit(-1);
		}	
	}
}
