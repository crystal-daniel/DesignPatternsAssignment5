import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Arrays;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ServerThread extends Thread {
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
			var outObjects = new ObjectOutputStream(sensorSocket.getOutputStream());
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
				outObjects.reset();
				outObjects.writeObject(values);
				System.out.println(Arrays.toString(values));
			}
		} catch (IOException e) {
			System.err.println("Could not listen on given port " + e);
		}
	}
}

