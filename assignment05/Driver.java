public class Driver {

	public static void main(String[] args) {
		if(args.length != 1) {
			System.out.println("Usage is: java Driver <port number>");
			System.exit(1);
		}
		var data = new WeatherData();
		int sensorPortNumber = Integer.parseInt(args[0]);
		var server = new ClimateServer(data, sensorPortNumber);
	}

}
