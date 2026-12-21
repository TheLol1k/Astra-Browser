export class AstraQuickChild extends JSWindowActorChild {
  receiveMessage({data}) {
    const doc = this.document;
    if (doc.documentURI.split("#")[0] !== data.home) return;
    doc.dispatchEvent(new this.contentWindow.CustomEvent("astra-frequent",{detail:data.sites.join(",")}));
  }
}
