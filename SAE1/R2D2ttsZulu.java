public class R2D2ttsZulu {
    private static final double FMIN = 150.0;
    private static final double FMAX = 3000.0;
    private static final String ALPHABET = "AÀBCÇDEÉÈFGHIJKLMNOPQRSTUVWXYZaàâbcçdeéèêëfgh'" +
            "iîïjklmnoôöpqrstuùvwxyz0123456789.;?";
    private static final double FREQUENCY_STEP = (FMAX - FMIN) / ALPHABET.length();
    private static final String VOYELLES = "AÀEÉÈIOUYaàâeéèiîïoôuùy";
    private static final String PONCTUATION = ",;:.?!" ;

    private static final int DUREE_VOYELLE_MS = 100;
    private static final int DUREE_CONSONNE_CHIFFRE_MS = 50;
    private static final int PAUSE_ENTRE_LETTRES_MS = 5;
    private static final int DUREE_ESPACE_MS = 50;
    private static final int DUREE_PONCTUATION_MS = 150;
    private static final int DUREE_SILENCE_FINAL_MS = 200;



    public static void main(String[] args) {
        String fichierEntree = null;
        String fichierSortie = "r2d2.wav"; // Fichier de sortie par défaut
        boolean jouerAudio = true;

        // 1. Analyse des options passées en ligne de commande
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("-f") && i + 1 < args.length) {
                fichierEntree = args[i + 1];
                i++; // On saute le nom du fichier au tour suivant
            } else if (args[i].equals("-o") && i + 1 < args.length) {
                fichierSortie = args[i + 1]; // Écrase le nom par défaut
                i++; // On saute le nom du fichier de sortie
            } else if (args[i].equals("-noplay")) {
                jouerAudio = false;
            } else if (args[i].equals("-nosave")) {
                fichierSortie = null;
            }
        }

        // 2. Lecture du texte (depuis un fichier ou depuis l'entrée standard)
        String texte;
        if (fichierEntree != null) {
            In lecteur = new In(fichierEntree);
            texte = lecteur.readAll();
        } else {
            System.out.println("Entrez votre texte (puis Ctrl+D sous Linux/Mac ou Ctrl+Z sous Windows) :");
            texte = StdIn.readAll();
        }

        // 3. Génération et restitution de la bande son
        double[] son = sonDuTexte(texte);

        if (fichierSortie != null) {
            StdAudio.save(fichierSortie, son);
            System.out.println("Fichier audio enregistré : " + fichierSortie);
        }

        if (jouerAudio) {
            StdAudio.play(son);
        }
    }

    /**
     * Traduit la chaine fournie en entrée en
     * un tableau d'échantillons représentant le signal audio
     * @param texte le texte à lire
     * @return le tableau des échantillons du signal audio
     */
    private static double[] sonDuTexte(String texte) {
        if (texte.equals(""))
            return sinus(0,0);
        int nbEchantillons = (int) (StdAudio.SAMPLE_RATE * (dureeDuTexteMs(texte) / 1000.0));
        double [] echantillonSymbole;
        double [] echantillonPause = sinus(0,PAUSE_ENTRE_LETTRES_MS);
        int lPause= echantillonPause.length;
        double [] echantillonFin = sinus(0,DUREE_SILENCE_FINAL_MS);
        int lFin= echantillonFin.length;
        int l;
        int pos=0;
        double[] son = new double[nbEchantillons];

        for (int i =0; i<texte.length(); i++){
            echantillonSymbole=sonDuSymbole(texte.charAt(i));
            l=echantillonSymbole.length;
            for (int k =0; k<l && pos + k < son.length;k++){
                son[pos+k]=echantillonSymbole[k];
            }
            pos += l;
            if (i<texte.length() -1) {
                for (int k = 0; k < lPause && pos + k < son.length; k++) {
                    son[pos + k] = echantillonPause[k];
                }
                pos += lPause;
            }
        }
        for (int k =0; k<lFin && pos + k < son.length;k++){
            son[pos+k]=echantillonFin[k];
        }
        return son;
    }

    /**
     * Génère le signal audio associé à un symbole 'prononçable'
     * @param symbole
     * @return le tableau des échantillons du signal audio
     */
    private static double[] sonDuSymbole(char symbole) {
        return sinus(frequence(symbole),dureeSymboleMs(symbole));
    }

    /**
     * Calcule la durée audio du symbole en paramètre
     * @param symbole
     * @return durée en ms
     */
    private static int dureeSymboleMs(char symbole) {
        if (symbole == ' ')
            return DUREE_ESPACE_MS;
//      PONCTUATION
        else if (PONCTUATION.indexOf(symbole)!=-1)
            return DUREE_PONCTUATION_MS;
//        Voyelles
        else if (VOYELLES.indexOf(symbole)!=-1)
            return DUREE_VOYELLE_MS;
        else if (ALPHABET.indexOf(symbole)!=-1)
            return DUREE_CONSONNE_CHIFFRE_MS;
        else return 0;


    }

    /**
     * Calcule la durée audio du texte en paramètre
     * @param texte
     * @return durée en ms
     */
    private static int dureeDuTexteMs(String texte) {
        int duree = 0;
        if (texte.equals(""))
            return duree;
        for (int i =0; i<texte.length(); i++){
            duree += dureeSymboleMs(texte.charAt(i)) + PAUSE_ENTRE_LETTRES_MS;
        }
        duree-=PAUSE_ENTRE_LETTRES_MS;
        duree+= DUREE_SILENCE_FINAL_MS;
        return duree;
    }

    /**
     * Calcule la fréquence de la sinusoïde associée au symbole
     * en paramètre.
     * @param symbole
     * @return fréquence associée au symbole, 0 si pas prononçable.
     */
    private static double frequence(char symbole) {
        int i = ALPHABET.indexOf(symbole);
        if (i==-1 || PONCTUATION.indexOf(symbole) != -1){
            return 0;
        }
        else{
            return FMIN + i * FREQUENCY_STEP;
        }


    }

    /**
     * Génère un signal sinusoïdal pur
     * @param frequence
     * @param dureeMs
     * @return tableau des échantillons
     */


    private static double[] sinus(double frequence, int dureeMs) {
        int nbEchantillons = (int) (StdAudio.SAMPLE_RATE * (dureeMs / 1000.0));
        double[] echantillons = new double[nbEchantillons];
        if (frequence == 0.0)
            return echantillons;
        for (int i = 0; i < nbEchantillons; i++)
            echantillons[i] = Math.sin(2.0 * Math.PI * frequence * i / StdAudio.SAMPLE_RATE);
        return echantillons;
    }

    // Vous définirez ici les méthodes nécessaires pour l'animation de R2D2
}
