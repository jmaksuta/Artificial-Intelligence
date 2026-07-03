package com.maksuta;

import java.util.Random;

public class NeuralNetwork {

    private static final String VOCAB = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.,!?;:()[]{}<>\"'`~@#$%^&*-_=+|\\/ \n\t";
    // private static final int VOCAB_SIZE = VOCAB.length();
    // private static final Map<Character, Integer> charToInt = new HashMap<>();
    // private static final Map<Integer, Character> intToChar = new HashMap<>();

    // static {
    // for (int i = 0; i < VOCAB_SIZE; i++) {
    // char c = VOCAB.charAt(i);
    // charToInt.put(c, i);
    // intToChar.put(i, c);
    // }
    // }

    private Vocabulary vocabulary;

    private final double[][] weights;
    private static final int seed = 42;

    public NeuralNetwork() {
        vocabulary = new Vocabulary(VOCAB.chars().mapToObj(c -> (char) c).toArray());
        weights = new double[vocabulary.size()][vocabulary.size()];
        Random random = new Random(seed);
        for (int i = 0; i < vocabulary.size(); i++) {
            for (int j = 0; j < vocabulary.size(); j++) {
                weights[i][j] = random.nextGaussian() * 0.01;
            }
        }
    }

    /**
     * Softmax Activiation Function
     * Turns raw network outputs (logits) into smooth probabilities adding up to
     * 1.0.
     * 
     * @param logits the network outputs before softmax activation.
     * @return the probabilities after softmax activation.
     */
    public double[] softmax(double[] logits) {
        double[] probs = new double[logits.length];
        double max = Double.NEGATIVE_INFINITY;
        for (double v : logits) {
            if (v > max) {
                max = v;
            }
        }

        double sum = 0.0;
        for (int i = 0; i < logits.length; i++) {
            probs[i] = Math.exp(logits[i] - max);
            sum += probs[i];
        }
        for (int i = 0; i < probs.length; i++) {
            probs[i] /= sum;
        }
        return probs;
    }

    public void train(String trainingText, int epochs, double learningRate) {
        System.out.println("Training the model...");

        for (int epoch = 0; epoch < epochs; epoch++) {
            double totalLoss = 0.0;
            int count = 0;

            for (int t = 0; t < trainingText.length() - 1; t++) {
                int currentIdx = this.vocabulary.getIndex(trainingText.charAt(t), 0);
                int targetIdx = this.vocabulary.getIndex(trainingText.charAt(t + 1), 0);

                // forward pass
                double[] logits = weights[currentIdx];
                double[] probabilities = softmax(logits);

                // calculate cross-entropy loss: -ln(probability of the correct target)
                totalLoss += -Math.log(Math.max(probabilities[targetIdx], 1e-15));
                count++;

                // backpropagation & gradient descent
                for (int j = 0; j < vocabulary.size(); j++) {
                    // the gradient formula for softmax with cross entropy is :
                    // output probablity - target ( where target is 1.0 for the true character, 0.0
                    // otherwise)
                    double targetVal = (j == targetIdx) ? 1.0 : 0.0;
                    double gradient = probabilities[j] - targetVal;

                    // adjust weightsw downward against the error gradient
                    weights[currentIdx][j] -= learningRate * gradient;
                }

            }

            if ((epoch + 1) % 50 == 0) {
                System.out.printf("Epoch %d/%d - Average Loss: %.4f%n", (epoch + 1), epochs, (totalLoss / count));
            }
        }
    }

    public String generate(Object startObj, int length) {
        StringBuilder builder = new StringBuilder();
        builder.append(startObj);
        Object current = startObj;
        Random rand = new Random();

        for (int i = 0; i < length; i++) {
            int currentIdx = this.vocabulary.getIndex(current, 0);
            double[] probs = softmax(weights[currentIdx]);

            double r = rand.nextDouble();
            double cumulativeProb = 0.0;
            int nextIdx = 0;

            for (int j = 0; j < vocabulary.size(); j++) {
                cumulativeProb += probs[j];
                if (r <= cumulativeProb) {
                    nextIdx = j;
                    break;
                }
            }

            current = this.vocabulary.getObject(nextIdx, null);
            builder.append(current.toString());
        }
        return builder.toString();
    }

    public static void main(String[] args) {
        NeuralNetwork llm = new NeuralNetwork();

        // String dataset = "hello world! this is a simple test dataset for the
        // micro-llm model. let's see how well it can learn and generate text based on
        // this input. hello world hello human hello world hello reader hello engineer";
        String dataset = "hello world! hello human! hello world! hello reader! hello engineer! hello man! hello woman! hello child! hello friend! hello cuz! hello my friend! hello pal! hola compadre! hola reader! hola engineer!";
        // String dataset = "hello world!";

        System.out.println("MicroLLM initialized with vocabulary: " + VOCAB);
        System.out.println("-----------------------------------------");
        System.out.println("Before Training Generation: " + llm.generate('h', 20));
        System.out.println("-----------------------------------------");

        llm.train(dataset, 2000, 0.2);

        System.out.println("-----------------------------------------");
        System.out.println("After Training Generation (Starting with 'h'): " + llm.generate('h', 50));
        System.out.println("-----------------------------------------");
        System.out.println("->" + llm.generate('h', 50));
        System.out.println("->" + llm.generate('h', 50));
    }

}
