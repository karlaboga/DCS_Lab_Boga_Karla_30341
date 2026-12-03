package DCS_FuzzyLab.Comparator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

public class ComparatorInput {
	public static void main(String[] args) throws InterruptedException, IOException {

		File file = new File("C:\\PetriInputData\\comparator.txt");
		Files.deleteIfExists(file.toPath());
		FileWriter fw = new FileWriter(file.getPath());

		for (int i = 0; i < 100; i++) {
			double angle = 2.0 * Math.PI * i / 50.0; // 2 perioade complete pe 100 pași
			float f1 = (float) Math.sin(angle); // P0: sine signal in [-1, 1]
			float f2 = (float) Math.cos(angle); // P1: cosine signal in [-1, 1]
			fw.write("P0:" + f1 + "F" + "," + "P1:" + f2 + "F\n");
		}

		fw.close();
		System.out.println("Done!");
	}
}