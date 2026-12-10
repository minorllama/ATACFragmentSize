# ATAC Fragment Size and Chromatin Accessibility
<p>
<a href="#wip"><img src="https://img.shields.io/badge/status-work_in_progress-ea7233?style=flat&labelColor=555555" alt="status:work in progress"></a>
</p>

In ATAC-seq short fragments are often associated with nucleosome-depleted accessible DNA, while longer fragments can reflect DNA associated with one or more nucleosomes: ATAC-seq uses Tn5 transposase, which preferentially inserts sequencing adapters into accessible DNA. Nearby insertions can produce short fragments, while insertions in linker DNA on either side of a nucleosome can produce longer fragments. 
This means a fragment can cover a base even when no Tn5 insertion occurred there. Two bases can have the same mean while having very different mixtures of short and long fragments with coverage from shorter reads being the signal of interest. The fragment size distribution over a base, therefore, can be correlated to accessibility, and can also show nucleosome-related periodicity; see the original [ATAC-seq study](https://doi.org/10.1038/nmeth.2688) and [ATACseqQC](https://pmc.ncbi.nlm.nih.gov/articles/PMC5831847/).


This command-line jar utility summarizes paired-end sequencing alignments over specified genomic intervals, such as regions in an ATAC-seq experiment. It queries an indexed BAM file and reports coverage and inferred fragment-size statistics at each position in each interval.

## Build

Install a JDK (Java 21 works) and sbt, then run:

```sh
sbt assembly
```

The executable jar is written to `target/scala-3.3.6/fragsize.jar`.

## Run

```sh
java -jar target/scala-3.3.6/fragsize.jar \
  -bam=sample.bam \
  '-coords=chr2:1000000-1000100;chr2:2000000-2000100' \
  '-cutoffs=100;200;500'
```

* The bam file must be indexed and its contig names must match the requested coordinates.
* Coordinates are 1-based and inclusive.
* Separate multiple intervals and integer cutoffs with semicolons and quote them to prevent the shell interpreting the separators.
* All three options are required.
* The output is streamed to stdout. 

For each interval, the program prints a tuple containing the number of records examined and accepted, followed by a tab-separated header and one row per base in ascending coordinate order. `chr`, `start[` and `end]` identify the entire requested interval on every row; the row's position is the interval start plus its zero-based row index. `AvgFrag` is the mean inferred insert size, `totalFrag` its sum, and `Cov` the number of accepted alignments covering that position. Each cutoff column counts alignments with inferred insert size less than or equal to that cutoff, so cutoff columns are cumulative. Positions without coverage have a mean of zero.

The filtering criterion for reads is [here](https://github.com/minorllama/ATACFragmentSize/blob/d5bd7dd533b6a3057b8a5f10782b1a8be6226e25/src/main/scala/bamanalyze.scala#L77-L83):
* Records are accepted when they and their mates are mapped, the pair is marked proper, the record is neither duplicate nor non-primary, mapping quality is at least 10, and inferred insert size is positive.

Coverage is accumulated across each accepted record's alignment start through alignment end, including any gaps in its CIGAR string; it is not coverage across the full inferred fragment. The positive-insert-size filter normally selects one record per pair. Output is written to standard output.

## Per-base statistics

For each position, let the contributing records be the accepted alignments whose alignment span covers that base, and let each record's size be its positive inferred insert size (in base pairs). The program computes:

- **`Cov`**: the number of contributing alignments. Local read coverage can indicate where accessible DNA was sampled, although it also depends on sequencing depth, mapping and other biases.
- **`totalFrag`**: the sum of their inferred insert sizes. This is the numerator for the mean; by itself it rises with both coverage and fragment length, so it is not a normalized accessibility measure.
- **`AvgFrag`**: `totalFrag / Cov`, or zero when `Cov` is zero. It summarizes the local mixture of inferred fragment lengths. A lower mean can suggest a greater contribution from short fragments, but the mean alone cannot distinguish different mixtures and is unstable at low coverage. Zero at an uncovered position means there is no observation, not that fragments have zero length.
- **Cutoff columns**: for each supplied cutoff `c`, the count of contributing alignments with insert size `<= c`. These counts are cumulative, not separate size bins. For example, the count between 101 and 200 bp can be obtained by subtracting the 100-bp count from the 200-bp count. Dividing a cutoff count by `Cov` gives its local fraction when `Cov > 0`; the program prints counts, not fractions.

**Interpretation limit:** these are statistics over the aligned span of the selected positive-insert-size record, not over the entire inferred fragment or both read ends. They include reference positions spanned by CIGAR gaps, apply no Tn5 insertion-site shift, and do not measure insertion counts or directly call nucleosomes. They can therefore differ substantially from fragment-span coverage or standard insertion-site profiles. Compare samples with appropriate depth normalization and consistent processing; these raw counts alone do not establish differential accessibility or nucleosome occupancy.

![authpr](https://raw.githubusercontent.com/minorllama/ml-notebooks/refs/heads/main/assets/author.svg)

<p>
  <a href="#what-im-looking-for"><img src="https://img.shields.io/badge/open_to-full--time_roles_%26_contracts-ea7233?style=flat&labelColor=555555" alt="Open to full-time roles and contracts"></a>
</p>

