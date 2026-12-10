# Visual editing for headless brXM (community edition)

A small Page Model API extension that makes the Experience manager's visual editing work for a headless (SPA) channel in Bloomreach Experience Manager community edition: edit buttons on the page, editing in the side panel, preview refresh after saving.

Unofficial and not affiliated with Bloomreach. Tested with brXM **16.1.0 and 16.1.1 community edition** and `@bloomreach/spa-sdk` **28.2**.

## Why it's needed

For visual editing of an SPA channel, the Experience manager needs to find markers in the rendered page: page meta-data, component meta-data and manage-content links. The SPA SDK takes these from the Page Model API (`meta.beginNodeSpan` / `meta.endNodeSpan` on components and documents) and renders them as HTML comments.

In the community edition, the CMS already writes that information for every component window, and the Page Model API has a hook to pass extra metadata on (`MetadataDecorator`), but nothing connects the two. The result: the channel loads in the editor, the SDK connects, and there are no edit buttons.

`ChannelManagerMetadataDecorator` connects them. For Experience manager preview requests only, it:

- copies each component window's channel-manager comments (preamble and epilogue) into `meta.beginNodeSpan` / `meta.endNodeSpan`, which includes the page meta-data the editor needs to recognize the page;
- adds a `MANAGE_CONTENT_LINK` comment with the document's handle id to every document, so the SDK's manage-content button works.

The live Page Model API is unchanged.

## Install

Either copy the two files into your site's components module:

- `src/main/java/.../ChannelManagerMetadataDecorator.java`
- `src/main/resources/META-INF/hst-assembly/overrides/addon/org/hippoecm/hst/pagemodelapi/v10/channel-manager-metadata.xml` (registers the decorator on the Page Model API valve)

or build the jar (`mvn package`) and add it as a dependency of your site webapp. Then rebuild and restart brXM (`mvn clean verify && mvn -Pcargo.run`).

## Also needed

The decorator only fills in the metadata. For visual editing you also need:

1. **A preview URL on the channel:** the property `org.hippoecm.hst.configuration.channel.PreviewURLChannelInfo_url` on `hst:channelinfo`, pointing at your frontend (e.g. `http://localhost:3000`). The Experience manager reads the channel's **preview configuration** (`<configuration>-preview`) once it exists, so set it there too. A preview configuration that doesn't exist yet is copied from the live one when the channel is first opened.
2. **A frontend that renders the markers:** load the page model with the preview token the CMS passes in the URL (`?token=...&server-id=...`, the SDK does this), render the root component's meta comments around the page and `page.getButton(TYPE_MANAGE_CONTENT_BUTTON, { content: document })` next to each document, and run the SDK in the browser so it can do the handshake. Call `page.sync()` after rendering.

A working example, a server-rendered frontend that reuses the templates of a static build, is described in [Visual editing for a site that has no server](https://michaelmetternich.com/articles/visual-editing-without-a-server/).

## Limitations

- Only tested with static (non-container) page components and manage-content buttons for existing documents. Containers, drag and drop and creating documents from the editor are untested.
- Menus are not decorated (`decorateCommonMenuMetadata` is empty).
- Other brXM versions: untested. Newer versions may already provide this.

## Contributing and security

Contributions are welcome: see [CONTRIBUTING.md](CONTRIBUTING.md). Please report security problems privately, as described in [SECURITY.md](SECURITY.md), not in a public issue. Changes are listed in [CHANGELOG.md](CHANGELOG.md).

## Licence

MIT, see [LICENSE](LICENSE).
