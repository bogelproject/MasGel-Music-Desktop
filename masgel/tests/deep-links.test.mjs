import assert from "node:assert/strict";
import {createDeepLink} from "../../pages/open/open.mjs";
for (const kind of ["song","playlist","album","artist","podcast","room"]) {
    assert.equal(createDeepLink("?kind="+kind+"&id=abC_12-x"),"masgel-music://open?kind="+kind+"&id=abC_12-x");
}
assert.equal(createDeepLink("?kind=song&id=abcd1234EFG&t=45"),"masgel-music://open?kind=song&id=abcd1234EFG&t=45");
for (const input of ["","?kind=unknown&id=abc","?kind=song&id=../x","?kind=song&id=https%3A%2F%2Fevil.com","?kind=album&id=a&t=30","?kind=song&id=a&id=b","?kind=song&id=a&url=https://example.com","?kind=song&id=a&t=-1","?kind=song&id=a&t=abc"]) {
    assert.equal(createDeepLink(input),null,input);
}
console.log("PASS: valid media kinds, timestamp, invalid IDs, injection and duplicate parameters");
