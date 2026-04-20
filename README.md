# sisyphus-data-parser
UI to take a sisyphus table backup and parse out the track/image/thr/author data


This repository has a Git submodule to the ShowTHR repository - this avoids having to publish ShowTHR to Maven or something.

However, it does mean that you need to make sure all the submodules are cloned.

Steps to do this:
1.  Define the data structure in the settings.json file
   - Collection/Track/Author data
2. Read in the img dir filenames
3. Read in the tracks filenames
4. Match all up in the track item objects
5. Make a UI to show large img files
  - Group tracks by Collection, author, or "all" tracks
  - Click on the image to
    - see reverse view (R)
    - associated metadata
    - download .thr track
    - render image in the ShowTHR app (embed library?  Merge this repo into ShowTHR?)
