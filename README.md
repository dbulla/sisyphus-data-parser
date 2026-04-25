# sisyphus-data-parser
UI to take a sisyphus table backup and parse out the track/image/thr/author data


This repository uses the code in my ShowTHR repository to draw the Sisyphus tracks to the screen - I'm usingGit submodules
to point to the ShowTHR repository - this avoids having to publish ShowTHR to Maven or something.

My IDE (IntelliJ) automatically clones the submodules (ShowTHR) correctly.  However, if you like using the command line,
 you have to clone it like this to bring in all the submodules:
`git clone --recurse-submodules https://github.com/dbulla/sisyphus-data-parser.git`

TBD more info here